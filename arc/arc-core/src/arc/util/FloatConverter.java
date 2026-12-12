package arc.util;

/**
 * Converts a float into a custom floating-point representation, with customized exponent and mantissa bit counts.
 * The resulting representation is stored as an int, with the sign bit in the most significant bit, the exponent bits
 * in the next most significant bits, and the mantissa bits in the least significant bits. Unused bits are zeroed.
 * <p>
 * Allows converting floats to smaller representation for bitfields. No computation with custom float format is supported.
 */
public class FloatConverter{
    private final int exponentBits;
    private final int mantissaBits;
    private final int exponentMask;
    private final int mantissaMask;
    private final int exponentBias;
    private final int minExponent;
    private final int maxExponent;

    private final int signShift;
    private final int signBits;

    public final float maxValue;

    /**
     * The number of bits used in the resulting representation equals to exponentBits + mantissaBits + 1
     * @param exponentBits number of bits used for the exponent (includes sign bit)
     * @param mantissaBits number of bits used for the mantissa (excludes sign bit)
     */
    public FloatConverter(int exponentBits, int mantissaBits){
        if(exponentBits < 2 || exponentBits > 8){
            throw new IllegalArgumentException("Exponent bits must be between 2 and 8");
        }
        if(mantissaBits < 1 || exponentBits + mantissaBits > 31){
            throw new IllegalArgumentException("Invalid mantissa bit count");
        }

        this.exponentBits = exponentBits;
        this.mantissaBits = mantissaBits;

        this.exponentMask = (1 << exponentBits) - 1;
        this.mantissaMask = (1 << mantissaBits) - 1;
        this.exponentBias = (1 << (exponentBits - 1)) - 1;

        this.minExponent = 1 - exponentBias;
        this.maxExponent = exponentBias;

        this.signShift = exponentBits + mantissaBits;
        this.signBits = -1 << signShift;

        maxValue = decode(pack(0, exponentMask - 1, mantissaMask));
    }

    /**
     * Converts a float into the custom floating-point representation.
     * Rounding mode: round to nearest, ties to even.
     */
    public int encode(float value){
        int bits = Float.floatToRawIntBits(value);
        int sign = bits >>> 31;

        if(value == 0.0f){
            return sign * signBits;
        }

        if(Float.isInfinite(value)){
            return pack(sign, exponentMask, 0);
        }

        if(Float.isNaN(value)){
            return pack(sign, exponentMask, 1);
        }

        double absValue = Math.abs((double)value);
        int exponent = Math.getExponent(absValue);

        // Subnormal target representation.
        if(exponent < minExponent){
            double scaled = Math.scalb(absValue, mantissaBits - minExponent);
            int mantissa = (int)Math.rint(scaled);

            if(mantissa == 0){
                return sign * signBits;
            }

            // Rounding may produce the smallest normal number.
            if(mantissa > mantissaMask){
                return pack(sign, 1, 0);
            }

            return pack(sign, 0, mantissa);
        }

        // Normal target representation.
        double scaled = Math.scalb(absValue, mantissaBits - exponent);
        long significand = (long)Math.rint(scaled);

        // Rounding may increase the exponent.
        if(significand > (1L << (mantissaBits + 1))){
            significand >>= 1;
            exponent++;
        }

        int encodedExponent = exponent + exponentBias;

        // Overflow to infinity.
        if(encodedExponent >= exponentMask){
            return pack(sign, exponentMask, 0);
        }

        int mantissa = (int)(significand - (1L << mantissaBits));

        return pack(sign, encodedExponent, mantissa);
    }

    /**
     * Converts the custom floating-point representation back to float.
     */
    public float decode(int encoded){
        int sign = (encoded >>> signShift) & 1;
        int exponent = (encoded >>> mantissaBits) & exponentMask;
        int mantissa = encoded & mantissaMask;

        double result;

        if(exponent == exponentMask){
            result = mantissa == 0 ? Double.POSITIVE_INFINITY : Double.NaN;
        }else if(exponent == 0){
            if(mantissa == 0){
                result = 0.0;
            }else{
                // Subnormal: no implicit leading 1.
                result = Math.scalb((double)mantissa, minExponent - mantissaBits);
            }
        }else{
            // Normal: implicit leading 1.
            double significand = 1.0 + (double)mantissa / (1L << mantissaBits);

            result = Math.scalb(significand, exponent - exponentBias);
        }

        float converted = (float)result;
        return sign == 0 ? converted : -converted;
    }

    private int pack(int sign, int exponent, int mantissa){
        return (sign * signBits) | (exponent << mantissaBits) | mantissa;
    }
}
