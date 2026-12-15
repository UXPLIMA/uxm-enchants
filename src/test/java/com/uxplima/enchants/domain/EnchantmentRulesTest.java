package com.uxplima.enchants.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.uxplima.enchants.domain.acquisition.Rolls;
import com.uxplima.enchants.domain.acquisition.RouteSettings;
import com.uxplima.enchants.domain.effect.Trigger;
import com.uxplima.enchants.domain.limit.LimitCalculation;
import org.junit.jupiter.api.Test;

class EnchantmentRulesTest {

    private static final LimitCalculation ROOMY = new LimitCalculation(10, 0, "enchants.limit", 0);

    private static CustomEnchantment enchantment(
            String id,
            String type,
            int maximum,
            int overpowered,
            Set<String> conflicts,
            Set<String> required,
            Set<String> removed,
            Set<String> groups) {
        return new CustomEnchantment(
                EnchantmentId.of(id),
                LocalisedText.of(id),
                LocalisedText.of(""),
                "common",
                type,
                List.of("swords"),
                Set.of("DIAMOND_SWORD"),
                Set.of("DIAMOND_SWORD"),
                maximum,
                ids(conflicts),
                ids(required),
                ids(removed),
                "",
                Trigger.ATTACK,
                List.of(),
                Map.of(),
                Set.of(AcquisitionRoute.TABLE),
                overpowered,
                groups);
    }

    private static Set<EnchantmentId> ids(Set<String> values) {
        return values.stream().map(EnchantmentId::of).collect(java.util.stream.Collectors.toSet());
    }

    private static CustomEnchantment simple(String id) {
        return enchantment(id, "offence", 3, 3, Set.of(), Set.of(), Set.of(), Set.of());
    }

    private final CustomEnchantment venom = simple("venom");
    private final CustomEnchantment frost =
            enchantment("frost", "offence", 3, 3, Set.of("blaze"), Set.of(), Set.of(), Set.of());
    private final CustomEnchantment blaze = simple("blaze");
    private final CustomEnchantment storm =
            enchantment("storm", "offence", 2, 5, Set.of(), Set.of("venom"), Set.of(), Set.of());
    private final CustomEnchantment evolved =
            enchantment("evolved", "offence", 1, 1, Set.of(), Set.of(), Set.of("venom"), Set.of());
    private final CustomEnchantment holy =
            enchantment("holy", "aura", 1, 1, Set.of(), Set.of(), Set.of(), Set.of("aura"));
    private final CustomEnchantment cursed =
            enchantment("cursed", "aura", 1, 1, Set.of(), Set.of(), Set.of(), Set.of("aura"));

    private final Catalogue catalogue = new Catalogue(
            List.of(venom, frost, blaze, storm, evolved, holy, cursed),
            List.of(),
            List.of(
                    new EnchantType("offence", LocalisedText.of("Offence"), "<red>", EnchantType.NO_LIMIT, true, 1),
                    new EnchantType("aura", LocalisedText.of("Aura"), "<gold>", 1, false, 2)),
            List.of());
    private final EnchantmentRules rules = new EnchantmentRules(catalogue);

    @Test
    void aFreeSlotTakesTheEnchantment() {
        EnchantmentRules.Decision decision = rules.decide(EnchantmentSet.empty(), venom, 2, ROOMY);

        assertThat(decision)
                .isInstanceOfSatisfying(
                        EnchantmentRules.Decision.Allowed.class,
                        allowed ->
                                assertThat(allowed.result().level(venom.id())).contains(2));
    }

    @Test
    void aLevelAboveTheMaximumNeedsOverpowering() {
        assertThat(rules.decide(EnchantmentSet.empty(), storm, 4, ROOMY))
                .isEqualTo(new EnchantmentRules.Decision.OverMaximumLevel(2));
        EnchantmentSet withVenom = EnchantmentSet.empty().with(venom.id(), 1);
        assertThat(rules.decide(withVenom, storm, 4, ROOMY, true))
                .isInstanceOf(EnchantmentRules.Decision.Allowed.class);
        assertThat(rules.decide(EnchantmentSet.empty(), venom, 0, ROOMY))
                .isEqualTo(new EnchantmentRules.Decision.OverMaximumLevel(3));
    }

    @Test
    void aConflictIsFoundFromEitherSide() {
        EnchantmentSet withBlaze = EnchantmentSet.empty().with(blaze.id(), 1);
        EnchantmentSet withFrost = EnchantmentSet.empty().with(frost.id(), 1);

        assertThat(rules.decide(withBlaze, frost, 1, ROOMY))
                .isEqualTo(new EnchantmentRules.Decision.Conflicts(blaze.id()));
        assertThat(rules.decide(withFrost, blaze, 1, ROOMY))
                .isEqualTo(new EnchantmentRules.Decision.Conflicts(frost.id()));
    }

    @Test
    void anExclusiveGroupAllowsOnlyOneMember() {
        EnchantmentSet withHoly = EnchantmentSet.empty().with(holy.id(), 1);

        assertThat(rules.decide(withHoly, cursed, 1, ROOMY))
                .isEqualTo(new EnchantmentRules.Decision.Conflicts(holy.id()));
    }

    @Test
    void aRequirementMustAlreadyBeOnTheItem() {
        assertThat(rules.decide(EnchantmentSet.empty(), storm, 1, ROOMY))
                .isEqualTo(new EnchantmentRules.Decision.MissingRequirement(venom.id()));
    }

    @Test
    void anEvolutionReplacesWhatItRemoves() {
        EnchantmentSet withVenom = EnchantmentSet.empty().with(venom.id(), 3);

        assertThat(rules.decide(withVenom, evolved, 1, new LimitCalculation(1, 0, "n", 1)))
                .isInstanceOfSatisfying(EnchantmentRules.Decision.Allowed.class, allowed -> {
                    assertThat(allowed.result().ids()).containsExactly(evolved.id());
                    assertThat(allowed.removed()).containsExactly(venom.id());
                });
    }

    @Test
    void aFullItemTakesNoNewEnchantmentButMayUpgradeOne() {
        LimitCalculation full = new LimitCalculation(1, 0, "n", 1);
        EnchantmentSet withVenom = EnchantmentSet.empty().with(venom.id(), 1);

        assertThat(rules.decide(withVenom, blaze, 1, full)).isEqualTo(new EnchantmentRules.Decision.LimitReached(full));
        assertThat(rules.decide(withVenom, venom, 2, full)).isInstanceOf(EnchantmentRules.Decision.Allowed.class);
    }

    @Test
    void aTypeLimitCountsEnchantmentsOfThatType() {
        EnchantType aura = catalogue.type("aura").orElseThrow();
        CustomEnchantment other = enchantment("glow", "aura", 1, 1, Set.of(), Set.of(), Set.of(), Set.of());
        EnchantmentRules wider =
                new EnchantmentRules(new Catalogue(List.of(holy, other), List.of(), List.of(aura), List.of()));
        EnchantmentSet withHoly = EnchantmentSet.empty().with(holy.id(), 1);

        assertThat(wider.decide(withHoly, other, 1, ROOMY))
                .isEqualTo(new EnchantmentRules.Decision.TypeLimitReached(aura));
        assertThat(wider.countOfType(withHoly, "aura")).isEqualTo(1);
    }

    @Test
    void theGrindstoneRemovesOnlyTypesThatAllowIt() {
        assertThat(rules.grindstoneMayRemove(venom.id())).isTrue();
        assertThat(rules.grindstoneMayRemove(holy.id())).isFalse();
        assertThat(rules.grindstoneMayRemove(EnchantmentId.of("unknown"))).isFalse();
    }

    @Test
    void aMaximumOfZeroMeansNoCeiling() {
        CustomEnchantment endless = enchantment("endless", "offence", 0, 0, Set.of(), Set.of(), Set.of(), Set.of());

        assertThat(endless.uncapped()).isTrue();
        assertThat(endless.clampLevel(500)).isEqualTo(500);
    }

    @Test
    void rollsStopAtTheCapAndASureChanceAlwaysLands() {
        List<Rolls.Candidate> candidates = List.of(
                new Rolls.Candidate(venom, 1, 100.0),
                new Rolls.Candidate(blaze, 2, 100.0),
                new Rolls.Candidate(frost, 1, 100.0));

        assertThat(Rolls.roll(candidates, new RouteSettings(true, 2, 1.0), new SplittableRandom(1)))
                .containsExactly(new Rolls.Grant(venom, 1), new Rolls.Grant(blaze, 2));
        assertThat(Rolls.roll(candidates, new RouteSettings(false, 2, 1.0), new SplittableRandom(1)))
                .isEmpty();
        assertThat(Rolls.roll(
                        List.of(new Rolls.Candidate(venom, 1, 0.0)),
                        new RouteSettings(true, 3, 1.0),
                        new SplittableRandom(1)))
                .isEmpty();
    }

    @Test
    void eachGrantDividesTheNextChance() {
        int seconds = 0;
        for (int seed = 0; seed < 1000; seed++) {
            List<Rolls.Grant> granted = Rolls.roll(
                    List.of(new Rolls.Candidate(venom, 1, 100.0), new Rolls.Candidate(blaze, 1, 100.0)),
                    new RouteSettings(true, 5, 1000.0),
                    new SplittableRandom(seed));
            seconds += granted.size() - 1;
        }
        assertThat(seconds).isLessThan(10);
    }
}
