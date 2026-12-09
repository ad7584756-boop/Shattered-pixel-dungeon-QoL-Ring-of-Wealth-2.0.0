package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;

/** A divine reward that permanently adds one other hero class's base talent branch. */
public class ScrollOfDivineBranch extends Scroll {

    {
        icon = ItemSpriteSheet.Icons.SCROLL_METAMORPH;
        stackable = false;
        unique = true;
    }

    @Override
    public boolean isKnown(){ return true; }

    @Override
    public void setKnown(){ }

    @Override
    public void doRead(){
        if (curUser.divineTalentClass != null){
            GLog.w(Messages.get(this, "already_chosen"));
            return;
        }
        ArrayList<HeroClass> choices = new ArrayList<>();
        for (HeroClass cls : HeroClass.values()) if (cls != curUser.heroClass) choices.add(cls);
        String[] names = new String[choices.size()];
        for (int i = 0; i < choices.size(); i++) names[i] = choices.get(i).title();
        GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(name()),
                Messages.get(this, "choose_desc"), names){
            @Override
            protected void onSelect(int index){
                if (index < 0 || index >= choices.size()) return;
                HeroClass selected = choices.get(index);
                curUser.divineTalentClass = selected;
                curUser.divineTalentSubClass = HeroSubClass.NONE;
                curUser.divineTalentArmorAbility = null;
                curUser.divineTalents = new ArrayList<>();
                Talent.initClassTalents(selected, curUser.divineTalents);
                if (curUser.subClass != null && curUser.subClass != HeroSubClass.NONE){
                    chooseDivineSubclass(curUser, () -> finishChoice(selected));
                } else {
                    finishChoice(selected);
                }
            }
        });
    }

    public static void chooseDivineSubclass(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, Runnable onComplete){
        if (hero == null || hero.divineTalentClass == null || hero.divineTalentSubClass != HeroSubClass.NONE){
            if (onComplete != null) onComplete.run();
            return;
        }
        HeroSubClass[] subclasses = hero.divineTalentClass.subClasses();
        String[] names = new String[subclasses.length];
        for (int i = 0; i < subclasses.length; i++) names[i] = subclasses[i].title();
        GameScene.show(new WndOptions(new HeroIcon(hero.divineTalentClass),
                Messages.get(ScrollOfDivineBranch.class, "divine_subclass_title"),
                Messages.get(ScrollOfDivineBranch.class, "divine_subclass_desc"), names){
            @Override
            protected void onSelect(int index){
                if (index >= 0 && index < subclasses.length){
                    hero.divineTalentSubClass = subclasses[index];
                    Talent.initSubclassTalents(subclasses[index], hero.divineTalents);
                    if (hero.armorAbility != null && hero.divineTalentArmorAbility == null){
                        chooseDivineAbility(hero, onComplete);
                        return;
                    }
                }
                if (onComplete != null) onComplete.run();
            }
        });
    }

    public static void chooseDivineAbility(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, Runnable onComplete){
        if (hero == null || hero.divineTalentClass == null || hero.divineTalentSubClass == HeroSubClass.NONE
                || hero.divineTalentArmorAbility != null){
            if (onComplete != null) onComplete.run();
            return;
        }
        ArmorAbility[] abilities = hero.divineTalentClass.armorAbilities();
        String[] names = new String[abilities.length];
        for (int i = 0; i < abilities.length; i++) names[i] = abilities[i].shortDesc();
        GameScene.show(new WndOptions(new HeroIcon(hero.divineTalentClass),
                Messages.get(ScrollOfDivineBranch.class, "divine_ability_title"),
                Messages.get(ScrollOfDivineBranch.class, "divine_ability_desc"), names){
            @Override
            protected void onSelect(int index){
                if (index >= 0 && index < abilities.length){
                    hero.divineTalentArmorAbility = abilities[index];
                    Talent.initArmorTalents(abilities[index], hero.divineTalents);
                }
                if (onComplete != null) onComplete.run();
            }
        });
    }

    private void finishChoice(HeroClass selected){
        ScrollOfDivineBranch.this.detach(curUser.belongings.backpack);
        ScrollOfDivineBranch.this.identify();
        ScrollOfDivineBranch.this.readAnimation();
        curUser.sprite.emitter().start(Speck.factory(Speck.STAR), 0.2f, 12);
        GLog.p(Messages.get(ScrollOfDivineBranch.class, "chosen", selected.title()));
    }

}
