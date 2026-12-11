package com.example.creditcardexpensetracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.creditcardexpensetracker.logic.Money;
import com.example.creditcardexpensetracker.logic.PinHasher;

import org.junit.Test;

import java.math.BigDecimal;

public class MoneyAndPinTest {

    @Test
    public void paisaConversion() {
        assertEquals(1349125, Money.toPaisa(new BigDecimal("13491.25")));
        assertEquals(1001, Money.toPaisa(new BigDecimal("10.005")));
        assertEquals(new BigDecimal("2763.14"), Money.fromPaisa(276314));
        assertNull(Money.parse("abc"));
    }

    @Test
    public void pinHash() {
        String salt = PinHasher.newSalt();
        String hash = PinHasher.hash("1234", salt);
        assertTrue(PinHasher.matches("1234", salt, hash));
        assertFalse(PinHasher.matches("4321", salt, hash));
        assertNotEquals(hash, PinHasher.hash("1234", PinHasher.newSalt()));
        assertNotEquals("1234", hash);
    }
}
