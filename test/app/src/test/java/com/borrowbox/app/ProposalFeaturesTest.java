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

    @Test
    public void testMember1StudentProfileAndBlindReview() {
        com.borrowbox.app.model.Student s = new com.borrowbox.app.model.Student();
        s.setBatch("65th");
        s.setSemester("Spring 2026");
        s.setAvatarUrl("content://media/avatar.jpg");
        s.setPhoneVisible(false);
        assertEquals("65th", s.getBatch());
        assertEquals("Spring 2026", s.getSemester());
        assertEquals("content://media/avatar.jpg", s.getAvatarUrl());
        assertFalse(s.isPhoneVisible());

        com.borrowbox.app.model.Rating rating = new com.borrowbox.app.model.Rating(
                1L, 10L, 1L, 2L, 5, "Punctual handover", System.currentTimeMillis());
        assertFalse(rating.isRevealed());
        rating.setRevealed(true);
        assertTrue(rating.isRevealed());
    }

    @Test
    public void testMember3EmergencySosAndRentalLifecycle() {
        long now = 2_000_000L;
        com.borrowbox.app.model.EmergencyRequest sos = new com.borrowbox.app.model.EmergencyRequest(
                1L, "Muhammad Tanjeem", "Electronics", "Charger",
                "DIU Library", 500, 30, now);
        assertEquals(com.borrowbox.app.model.EmergencyRequest.STATUS_OPEN, sos.getStatus());
        assertFalse(sos.isExpired(now + 10 * 60_000L));
        assertTrue(sos.isExpired(now + 30 * 60_000L));

        assertTrue(com.borrowbox.app.domain.RentalStateMachine.canTransition(
                com.borrowbox.app.model.RentalStatus.REQUESTED,
                com.borrowbox.app.model.RentalStatus.EXPIRED));
        assertTrue(com.borrowbox.app.domain.RentalStateMachine.canTransition(
                com.borrowbox.app.model.RentalStatus.RETURNED,
                com.borrowbox.app.model.RentalStatus.COMPLETED));

        com.borrowbox.app.model.Product prod = new com.borrowbox.app.model.Product();
        prod.setTags("usb-c, fast-charger, lab");
        assertTrue(prod.getTags().contains("usb-c"));

        com.borrowbox.app.model.Rental rental = new com.borrowbox.app.model.Rental();
        rental.setDeclineReason("Currently in lab exam");
        assertEquals("Currently in lab exam", rental.getDeclineReason());
    }

    @Test
    public void testTrustScoreBorrowingRestrictionAndDepositLock() {
        assertTrue(com.borrowbox.app.domain.TrustScoreEngine.isBorrowingRestricted(49));
        assertFalse(com.borrowbox.app.domain.TrustScoreEngine.isBorrowingRestricted(50));
        assertTrue(com.borrowbox.app.domain.TrustScoreEngine.isDepositItemLocked(45, 500.0));
        assertFalse(com.borrowbox.app.domain.TrustScoreEngine.isDepositItemLocked(45, 0.0));
        assertFalse(com.borrowbox.app.domain.TrustScoreEngine.isDepositItemLocked(80, 500.0));
    }
}
