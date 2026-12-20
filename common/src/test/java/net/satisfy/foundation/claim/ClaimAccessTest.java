package net.satisfy.foundation.claim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

class ClaimAccessTest {
    private static boolean permits(ClaimData data, Claim claim, Claim.Rule rule) {
        return ClaimAccess.permits(data, claim, rule, TestClaims.OTHER, null);
    }

    @Test
    void strangersAreKeptOutUntilTheyAreFriends() {
        ClaimData data = new ClaimData();
        Claim claim = TestClaims.square("id", TestClaims.OWNER, 0, 0, 4);
        assertTrue(ClaimAccess.permits(data, claim, Claim.Rule.BUILD, TestClaims.OWNER, null));
        assertFalse(permits(data, claim, Claim.Rule.BUILD));
        assertTrue(permits(data, claim, Claim.Rule.VISIBILITY));
        data.addFriend(TestClaims.OWNER, TestClaims.OTHER, "Friend");
        assertTrue(permits(data, claim, Claim.Rule.BUILD));
        data.removeFriend(TestClaims.OWNER, TestClaims.OTHER);
        assertFalse(permits(data, claim, Claim.Rule.BUILD));
    }

    @Test
    void ownerOnlyExcludesFriends() {
        ClaimData data = new ClaimData();
        data.addFriend(TestClaims.OWNER, TestClaims.OTHER, "Friend");
        Claim claim = TestClaims.square("id", TestClaims.OWNER, 0, 0, 4);
        assertFalse(permits(data, claim.withFlags(Claim.Rule.BUILD.write(0, Claim.Access.OWNER)), Claim.Rule.BUILD));
        assertTrue(permits(new ClaimData(), claim.withFlags(Claim.Rule.BUILD.write(0, Claim.Access.EVERYONE)), Claim.Rule.BUILD));
    }

    @Test
    void sharedAreasProtectNothing() {
        ClaimData data = new ClaimData();
        data.put(TestClaims.of("id", TestClaims.OWNER, TestClaims.OVERWORLD, 0, 0, 1, 1, new byte[]{1}, true));
        assertNull(data.at(TestClaims.OVERWORLD, 0, 0));
    }

    @Test
    void findsClaimsOfOthersThatOverlap() {
        Claim existing = TestClaims.square("a", TestClaims.OWNER, 0, 0, 4);
        List<Claim> claims = List.of(existing);
        assertSame(existing, ClaimRequests.overlap(claims, TestClaims.square("b", TestClaims.OTHER, 12, 12, 4)));
        assertSame(existing, ClaimRequests.overlap(claims, TestClaims.square("b", TestClaims.OTHER, -40, -40, 40)));
        assertNull(ClaimRequests.overlap(claims, TestClaims.square("b", TestClaims.OTHER, 16, 0, 4)));
        assertNull(ClaimRequests.overlap(claims, TestClaims.square("b", TestClaims.OTHER, -16, 0, 4)));
        assertNull(ClaimRequests.overlap(claims, TestClaims.square("b", TestClaims.OWNER, 0, 0, 4)));
        assertNull(ClaimRequests.overlap(claims, TestClaims.of("b", TestClaims.OTHER, "minecraft:the_nether", 0, 0, 1, 1, new byte[]{1}, false)));
    }

    @Test
    void matchesDimensionPatterns() {
        assertTrue(ClaimAccess.matches(List.of(" minecraft:the_end "), "minecraft:the_end"));
        assertTrue(ClaimAccess.matches(List.of("aether:*"), "aether:the_aether"));
        assertFalse(ClaimAccess.matches(List.of("aether:*"), "aether2:the_aether"));
        assertFalse(ClaimAccess.matches(List.of(), "minecraft:the_end"));
    }

    @Test
    void dataSurvivesSaving() {
        ClaimData data = new ClaimData();
        data.put(TestClaims.square("id", TestClaims.OWNER, 0, 0, 4));
        data.addFriend(TestClaims.OWNER, TestClaims.OTHER, "Friend");
        data.seen(TestClaims.OWNER, 42);
        data.setBonus(TestClaims.OWNER, new ClaimData.Bonus(1, 2, 3));
        data.setGranted(TestClaims.OWNER, new ClaimData.Granted(4, 5, 6));
        data.setLocation(TestClaims.OWNER, Claim.Access.FRIENDS);
        data.toggleBypass(TestClaims.OWNER);
        data.block(TestClaims.OWNER, new ClaimData.Blocked(System.currentTimeMillis(), "Drill", TestClaims.OVERWORLD, 1, 2, 3), 1_000_000, 5);
        data.forced(TestClaims.OVERWORLD).add(99);
        CompoundTag saved = data.save(new CompoundTag(), null);
        ClaimData loaded = ClaimData.load(saved, null);
        assertEquals(saved, loaded.save(new CompoundTag(), null));
        assertEquals("id", loaded.at(TestClaims.OVERWORLD, 1, 1).id());
        assertTrue(loaded.isFriend(TestClaims.OWNER, TestClaims.OTHER));
        assertTrue(loaded.bypassing(TestClaims.OWNER));
        assertEquals(42L, loaded.lastSeen(TestClaims.OWNER));
        assertTrue(loaded.forced(TestClaims.OVERWORLD).contains(99));
        assertEquals(1, loaded.blocked(TestClaims.OWNER).size());
    }

    @Test
    void emptyDataLoads() {
        assertTrue(ClaimData.load(new CompoundTag(), null).all().isEmpty());
    }
}
