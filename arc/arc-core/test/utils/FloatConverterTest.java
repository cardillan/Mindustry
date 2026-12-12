package utils;

import arc.math.*;
import arc.util.*;
import org.junit.*;

public class FloatConverterTest{
    static FloatConverter converter;

    @BeforeClass
    public static void setup(){
        converter = new FloatConverter(4, 5);
    }

    static float encdec(float value){
        return converter.decode(converter.encode(value));
    }

    static void assertEquals(float expected, float actual){
        Assert.assertEquals(null, expected, actual, 0f);
    }

    @Test
    public void testConversions(){
        assertEquals(0f, encdec(0f));
        assertEquals(9.765625E-4f, encdec(0.001f));
        assertEquals(9.765625E-4f, encdec(9.765625E-4f));
        assertEquals(0.015625f, encdec(0.015625f));
        assertEquals(0.5f, encdec(0.5f));
        assertEquals(1f, encdec(1f));
        assertEquals(1.5f, encdec(1.5f));
        assertEquals(3.125f, encdec(3.1415927f));
        assertEquals(15f, encdec(15f));
        assertEquals(76f, encdec(75f));
        assertEquals(100f, encdec(100f));
        assertEquals(248f, encdec(250f));
        assertEquals(252f, encdec(251f));
        assertEquals(252f, encdec(252f));
        assertEquals(Float.POSITIVE_INFINITY, encdec(Float.POSITIVE_INFINITY));
        assertEquals(Float.NaN, encdec(Float.NaN));

        assertEquals(-0f, encdec(-0f));
        assertEquals(-9.765625E-4f, encdec(-0.001f));
        assertEquals(-9.765625E-4f, encdec(-9.765625E-4f));
        assertEquals(-0.015625f, encdec(-0.015625f));
        assertEquals(-0.5f, encdec(-0.5f));
        assertEquals(-1f, encdec(-1f));
        assertEquals(-1.5f, encdec(-1.5f));
        assertEquals(-3.125f, encdec(-3.1415927f));
        assertEquals(-15f, encdec(-15f));
        assertEquals(-76f, encdec(-75f));
        assertEquals(-100f, encdec(-100f));
        assertEquals(-248f, encdec(-250f));
        assertEquals(-252f, encdec(-251f));
        assertEquals(-252f, encdec(-252f));
        assertEquals(Float.NEGATIVE_INFINITY, encdec(Float.NEGATIVE_INFINITY));

        assertEquals(252f, converter.maxValue);

        Assert.assertTrue(converter.encode(1f) > 0);
        Assert.assertTrue(converter.encode(-1f) < 0);

    }
}
