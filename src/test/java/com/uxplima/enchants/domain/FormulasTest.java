package com.uxplima.enchants.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.uxplima.enchants.domain.acquisition.RouteSettings;
import com.uxplima.enchants.domain.limit.LimitCalculation;
import org.junit.jupiter.api.Test;

class FormulasTest {

    @Test
    void eachCurveGrowsFromZeroAtTheFirstLevel() {
        assertThat(Curve.LINEAR.growthAt(1)).isZero();
        assertThat(Curve.LINEAR.growthAt(5)).isEqualTo(4.0);
        assertThat(Curve.DIMINISHING.growthAt(5)).isEqualTo(2.0);
        assertThat(Curve.EXPONENTIAL.growthAt(4)).isEqualTo(7.0);
        assertThatThrownBy(() -> Curve.LINEAR.growthAt(0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aModifierAddsOrMultipliesAndStopsAtItsCap() {
        Modifier add = new Modifier(10, 5, 25, ModifierMode.ADD, Curve.LINEAR);
        Modifier multiply = Modifier.of(10, 0.5, ModifierMode.MULTIPLY, Curve.LINEAR);

        assertThat(add.valueAt(1)).isEqualTo(10.0);
        assertThat(add.valueAt(3)).isEqualTo(20.0);
        assertThat(add.valueAt(9)).isEqualTo(25.0);
        assertThat(multiply.valueAt(3)).isEqualTo(20.0);
        assertThat(Modifier.constant(7.4).wholeAt(3)).isEqualTo(7);
        assertThat(add.capped()).isTrue();
        assertThat(multiply.capped()).isFalse();
    }

    @Test
    void aChargeBandIsTheHighestOneReached() {
        ChargeBands bands = new ChargeBands(List.of(
                new ChargeBands.Band(0, "<red>"),
                new ChargeBands.Band(50, "<green>"),
                new ChargeBands.Band(25, "<gold>")));

        assertThat(bands.formatFor(80)).contains("<green>");
        assertThat(bands.formatFor(30)).contains("<gold>");
        assertThat(bands.formatFor(0)).contains("<red>");
        assertThat(ChargeBands.percentOf(1, 3)).isEqualTo(33);
        assertThat(ChargeBands.percentOf(5, 0)).isZero();
        assertThat(ChargeBands.none().formatFor(50)).isEmpty();
    }

    @Test
    void aLimitIsTheLargerOfTheBaseAndTheGrantedNode() {
        LimitCalculation plain = new LimitCalculation(3, 0, "enchants.limit", 2);
        LimitCalculation raised = new LimitCalculation(3, 5, "enchants.limit.5", 5);

        assertThat(plain.total()).isEqualTo(3);
        assertThat(plain.remaining()).isEqualTo(1);
        assertThat(raised.raisedByNode()).isTrue();
        assertThat(raised.hasRoom()).isFalse();
    }

    @Test
    void anEnchantmentSetKeepsLevelsFromOne() {
        EnchantmentId sharp = EnchantmentId.of("sharp");
        EnchantmentSet set = EnchantmentSet.empty().with(sharp, 2);

        assertThat(set.level(sharp)).contains(2);
        assertThat(set.without(sharp).isEmpty()).isTrue();
        assertThatThrownBy(() -> new EnchantmentSet(Map.of(sharp, 0))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> EnchantmentId.of("Bad Id")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aLocalisedTextFallsBackByLanguageThenToTheDefault() {
        LocalisedText text = new LocalisedText(Map.of(Locale.forLanguageTag("tr-TR"), "Keskin"), "Sharp");

        assertThat(text.in(Locale.forLanguageTag("tr-TR"))).isEqualTo("Keskin");
        assertThat(text.in(Locale.forLanguageTag("tr"))).isEqualTo("Keskin");
        assertThat(text.in(Locale.ENGLISH)).isEqualTo("Sharp");
    }

    @Test
    void slotGroupsCoverTheirSlots() {
        assertThat(SlotGroup.ARMOR.covers(SlotGroup.BOOTS)).isTrue();
        assertThat(SlotGroup.HANDS.covers(SlotGroup.OFFHAND)).isTrue();
        assertThat(SlotGroup.MAINHAND.covers(SlotGroup.OFFHAND)).isFalse();
        assertThat(SlotGroup.byId(" Armor ")).contains(SlotGroup.ARMOR);
    }

    @Test
    void routeSettingsRefuseAReductionBelowOne() {
        assertThatThrownBy(() -> new RouteSettings(true, 1, 0.5)).isInstanceOf(IllegalArgumentException.class);
        assertThat(Modifier.constant(1).valueAt(1)).isCloseTo(1.0, within(1e-9));
    }
}
