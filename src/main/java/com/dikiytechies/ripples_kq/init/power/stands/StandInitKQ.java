package com.dikiytechies.ripples_kq.init.power.stands;

import com.dikiytechies.ripples_kq.init.power.AddonStandAbilities;
import com.dikiytechies.ripples_kq.powersystem.standpower.killer_queen.type.KillerQueenPowerType;
import com.github.standobyte.jojo.init.power.ModStandAbilities;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;

import static com.github.standobyte.jojo.init.power.ModStands.SWITCH_SPECIAL;
import static com.github.standobyte.jojo.init.power.ModStands.USE_SPECIAL;

public class StandInitKQ {
    public static KillerQueenPowerType create(ResourceLocation id) {
        return new KillerQueenPowerType(
                new StandStats(
                        16,
                        13,
                        2, 2,
                        13,
                        12),

                new MovesetBuilder()
                        .addHumanoidStandStuff()
                        .addItemUsage()
                        .addAbility("punch", AddonStandAbilities.KQ_PUNCH,
                                punch -> {
                                    punch.setDefaultPhaseLength(ActionPhase.WINDUP, 10);
                                    punch.setDefaultPhaseLength(ActionPhase.RECOVERY, 10);
                                })
                        .addAbility("punch2", ModStandAbilities.PUNCH)
                        .addAbility("punch3", ModStandAbilities.PUNCH,
                                punch -> punch.setDefaultPhaseLength(ActionPhase.RECOVERY, 15))
                        .addAbility("barrage", ModStandAbilities.BARRAGE)
                        .addAbility("heavy_punch", ModStandAbilities.HEAVY_PUNCH)
                        .addAbility("finisher", ModStandAbilities.HEAVY_PUNCH, Ability::initIsFinisher)
                        .addAbility("heavy_charged", ModStandAbilities.HEAVY_CHARGED)

                        .addAbility("guard", ModStandAbilities.GUARD)
                        .addAbility("grab", ModStandAbilities.GRAB)

                        .addAbility("detonate_bomb", AddonStandAbilities.DETONATE_BOMB)
                        .addAbility("contact_bomb", AddonStandAbilities.CONTACT_BOMB)

                        .addAbility("plant_item_bomb", AddonStandAbilities.PLANT_ITEM_BOMB)

                        .addAbility("touch", AddonStandAbilities.TOUCH)

                        .makeControlScheme("hotbar")
                        .bind("punch", InputMethod.CLICK, InputKey.LMB)
                        .bind("barrage", InputMethod.HOLD, InputKey.LMB)
                        .bind("touch", InputMethod.HOLD, InputKey.LMB.withModifier(InputKey.Modifier.CONTROL))
                        .bind("heavy_punch", InputMethod.CLICK, InputKey.RMB)
                        .bind("heavy_charged", InputMethod.HOLD, InputKey.RMB)
                        .bind("detonate_bomb", InputMethod.HOLD, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))
                        .bind("guard", InputMethod.CLICK, InputKey.MMB)
                        .bind("grab", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))

                        .bind("plant_item_bomb", InputMethod.CLICK, InputKey.I)

                        .makeHotbar(0, USE_SPECIAL, SWITCH_SPECIAL)
                        .addToHotbar("detonate_bomb", 0, InputMethod.CLICK) // not going to replace it. Having this here causes low latency
                        .addHotbarSlotVariation("contact_bomb", "detonate_bomb", InputKey.Modifier.CONTROL, InputMethod.CLICK)
                        .finalizeControlScheme()

                        .addSkill(StandUnlockableSkill.startingAbility("punch"))
                        .addSkill(StandUnlockableSkill.startingAbility("barrage"))
                        .addSkill(StandUnlockableSkill.startingAbility("heavy_punch"))
                        .addSkill(StandUnlockableSkill.startingAbility("finisher"))
                        .addSkill(StandUnlockableSkill.startingAbility("heavy_charged"))
                        .addSkill(StandUnlockableSkill.startingAbility("guard"))
                        .addSkill(StandUnlockableSkill.startingAbility("grab").setIncomplete())
                , id)

                .discTooltipWIP()
                .init(stand -> stand.discCategoryPriority = 10);
    }
}
