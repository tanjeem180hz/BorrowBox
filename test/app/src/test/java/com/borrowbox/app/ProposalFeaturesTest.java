package com.borrowbox.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.borrowbox.app.domain.BookingLockManager;
import com.borrowbox.app.domain.QrToken;
import com.borrowbox.app.domain.exception.AuthenticationException;
import com.borrowbox.app.domain.exception.InvalidInputException;
import com.borrowbox.app.domain.exception.PaymentFailedException;
import com.borrowbox.app.domain.exception.SlotUnavailableException;
import com.borrowbox.app.domain.exception.TokenInvalidException;
import com.borrowbox.app.domain.payment.BkashSimulator;
import com.borrowbox.app.domain.payment.CashRecord;
import com.borrowbox.app.domain.payment.NagadSimulator;
import com.borrowbox.app.domain.payment.Payable;
import com.borrowbox.app.model.AuditLog;
import com.borrowbox.app.model.User;
import com.borrowbox.app.model.WishlistItem;
import com.borrowbox.app.ui.auth.AuthViewModel;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.Test;

public class ProposalFeaturesTest {

    @Test
    public void testPayablePolymorphism() {
        Payable[] methods = {new BkashSimulator(), new NagadSimulator(), new CashRecord()};
        String[] expectedPrefixes = {"BKH-", "NGD-", "CSH-"};

        for (int i = 0; i < methods.length; i++) {
            String txn = methods[i].pay(240.0, "RENTAL-1");
            assertNotNull(txn);
            assertTrue(txn.startsWith(expectedPrefixes[i]));

            String ref = methods[i].refund(200.0, "REFUND-1");
            assertNotNull(ref);
            assertTrue(ref.startsWith(expectedPrefixes[i] + "REF-"));
        }
    }

    @Test(expected = PaymentFailedException.class)
    public void testPayableRejectsNonPositiveAmount() {
        Payable bkash = new BkashSimulator();
        bkash.pay(0.0, "RENTAL-ERR");
    }

    @Test
    public void testQrTokenSingleUseAndValidity() {
        long now = 1_000_000L;
        QrToken token = new QrToken(42L, "ABCD1234", now);
        assertFalse(token.isUsed());
        assertFalse(token.isExpired(now + 60_000L));

        token.validateAndConsume("BORROWBOX:RENTAL:42:TOKEN:ABCD1234", now + 60_000L);
        assertTrue(token.isUsed());
    }

    @Test(expected = TokenInvalidException.class)
    public void testQrTokenRejectsReuse() {
        long now = 1_000_000L;
        QrToken token = new QrToken(42L, "ABCD1234", now);
        token.validateAndConsume(token.toPayload(), now + 1000L);
        token.validateAndConsume(token.toPayload(), now + 2000L);
    }

    @Test(expected = TokenInvalidException.class)
    public void testQrTokenRejectsExpired() {
        long now = 1_000_000L;
        QrToken token = new QrToken(42L, "ABCD1234", now);
        token.validateAndConsume(token.toPayload(), now + QrToken.EXPIRY_MILLIS + 1L);
    }

    @Test
    public void testBookingLockManagerPerProduct() {
        ReentrantLock lock1a = BookingLockManager.getLock(101L);
        ReentrantLock lock1b = BookingLockManager.getLock(101L);
        ReentrantLock lock2 = BookingLockManager.getLock(102L);

        assertSame(lock1a, lock1b);
        assertFalse(lock1a == lock2);
    }

    @Test
    public void testPasswordStrengthValidation() {
        assertTrue(AuthViewModel.isStrongPassword("DiuPass2026"));
        assertFalse(AuthViewModel.isStrongPassword("short1"));
        assertFalse(AuthViewModel.isStrongPassword("onlyletters"));
        assertFalse(AuthViewModel.isStrongPassword("12345678"));
    }

    @Test
    public void testCustomExceptionsAndModels() {
        assertEquals("guest", User.ROLE_GUEST.toLowerCase());
        AuditLog log = new AuditLog(1L, "LOGIN", "ok", 12345L);
        assertEquals("LOGIN", log.getAction());
        WishlistItem item = new WishlistItem(1L, 5L, 12345L);
        assertEquals(5L, item.getProductId());

        assertNotNull(new InvalidInputException("bad").getMessage());
        assertNotNull(new AuthenticationException("locked").getMessage());
        assertNotNull(new SlotUnavailableException("busy").getMessage());
    }
}
