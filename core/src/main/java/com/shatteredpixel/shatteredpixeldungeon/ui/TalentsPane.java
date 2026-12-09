/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class TalentsPane extends ScrollPane {

	ArrayList<TalentTierPane> panes = new ArrayList<>();
	ArrayList<ColorBlock> separators = new ArrayList<>();
	ArrayList<TalentTierPane> divinePanes = new ArrayList<>();
	ArrayList<ColorBlock> divineSeparators = new ArrayList<>();
	RenderedTextBlock divineTitle;

	ColorBlock sep;
	ColorBlock blocker;
	RenderedTextBlock blockText;

	public TalentsPane( TalentButton.Mode mode ) {
		this( mode, Dungeon.hero.talents );
	}

	public TalentsPane( TalentButton.Mode mode, ArrayList<LinkedHashMap<Talent, Integer>> talents ) {
		super(new Component());

		Ratmogrify.useRatroicEnergy = Dungeon.hero != null && Dungeon.hero.armorAbility instanceof Ratmogrify;

		int maxTiersAvailable = 1;

		if (mode == TalentButton.Mode.INFO){
			if (!Badges.isUnlocked(Badges.Badge.LEVEL_REACHED_1)){
				maxTiersAvailable = 1;
			} else if (!Badges.isUnlocked(Badges.Badge.LEVEL_REACHED_2) || !Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_2)){
				maxTiersAvailable = 2;
			} else if (!Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_4)){
				maxTiersAvailable = 3;
			} else {
				maxTiersAvailable = Talent.MAX_TALENT_TIERS;
			}
		} else {
			while (maxTiersAvailable < Talent.MAX_TALENT_TIERS
					&& Dungeon.hero.lvl+1 >= Talent.tierLevelThresholds[maxTiersAvailable+1]){
				maxTiersAvailable++;
			}
		}

		int tiersAvailable = maxTiersAvailable;
		if (mode != TalentButton.Mode.INFO){
			if (tiersAvailable > 2 && Dungeon.hero.subClass == HeroSubClass.NONE){
				tiersAvailable = 2;
			} else if (tiersAvailable > 3 && Dungeon.hero.armorAbility == null){
				tiersAvailable = 3;
			}
		}
		tiersAvailable = Math.min(tiersAvailable, talents.size());

		for (int i = 0; i < tiersAvailable; i++){
			if (talents.get(i).isEmpty()) continue;
			TalentTierPane pane = new TalentTierPane(talents.get(i), i+1, mode, this, false);
			panes.add(pane);
			content.add(pane);
			ColorBlock sep = new ColorBlock(0, 1, 0xFF000000);
			separators.add(sep);
			content.add(sep);
		}

		if (mode != TalentButton.Mode.METAMORPH_CHOOSE && Dungeon.hero != null
				&& Dungeon.hero.divineTalentClass != null && !Dungeon.hero.divineTalents.isEmpty()){
			divineTitle = PixelScene.renderTextBlock(Messages.get(this, "divine_branch_title", Dungeon.hero.divineTalentClass.title()), 8);
			divineTitle.hardlight(Window.TITLE_COLOR);
			content.add(divineTitle);

			int divineTiersAvailable = maxTiersAvailable;
			if (mode != TalentButton.Mode.INFO){
				if (divineTiersAvailable > 2 && Dungeon.hero.divineTalentSubClass == HeroSubClass.NONE){
					divineTiersAvailable = 2;
				} else if (divineTiersAvailable > 3 && Dungeon.hero.divineTalentArmorAbility == null){
					divineTiersAvailable = 3;
				}
			}
			divineTiersAvailable = Math.min(divineTiersAvailable, Dungeon.hero.divineTalents.size());
			for (int i = 0; i < divineTiersAvailable; i++){
				if (Dungeon.hero.divineTalents.get(i).isEmpty()) continue;
				TalentTierPane pane = new TalentTierPane(Dungeon.hero.divineTalents.get(i), i+1, mode, this, true);
				divinePanes.add(pane);
				content.add(pane);
				ColorBlock separator = new ColorBlock(0, 1, 0xFF000000);
				divineSeparators.add(separator);
				content.add(separator);
			}
		} else {
			divineTitle = null;
		}

		sep = new ColorBlock(0, 1, 0xFF000000);
		content.add(sep);

		blocker = new ColorBlock(0, 0, 0xFF222222);
		content.add(blocker);

		if (tiersAvailable == 1) {
			blockText = PixelScene.renderTextBlock(Messages.get(this, "unlock_tier2"), 6);
			content.add(blockText);
		} else if (tiersAvailable == 2) {
			blockText = PixelScene.renderTextBlock(Messages.get(this, "unlock_tier3"), 6);
			content.add(blockText);
		} else if (tiersAvailable == 3) {
			blockText = PixelScene.renderTextBlock(Messages.get(this, "unlock_tier4"), 6);
			content.add(blockText);
		} else {
			blockText = null;
		}

		// Natural z-order: later tiers on top (reversed bringToFront hid tier 2+ tooltips under tier 1).
	}

	private void refreshAllPanes(){
		for (TalentTierPane pane : panes){ pane.setupStars(); pane.layout(); }
		for (TalentTierPane pane : divinePanes){ pane.setupStars(); pane.layout(); }
		layout();
	}

	@Override
	protected void layout() {
		super.layout();

		float top = 0;
		for (int i = 0; i < panes.size(); i++){
			top += 2;
			panes.get(i).setRect(x, top, width, 0);
			top = panes.get(i).bottom();

			separators.get(i).x = 0;
			separators.get(i).y = top + 2;
			separators.get(i).size(width, 1);

			top += 3;

		}

		if (divineTitle != null){
			top += 4;
			divineTitle.maxWidth((int)width);
			divineTitle.setPos(x + Math.max(0, (width - divineTitle.width())/2f), top);
			top = divineTitle.bottom() + 2;
			for (int i = 0; i < divinePanes.size(); i++){
				top += 2;
				divinePanes.get(i).setRect(x, top, width, 0);
				top = divinePanes.get(i).bottom();
				divineSeparators.get(i).x = 0;
				divineSeparators.get(i).y = top + 2;
				divineSeparators.get(i).size(width, 1);
				top += 3;
			}
		}

		float bottom;
		if (blockText != null) {
			bottom = Math.max(height, top + 20);

			blocker.x = 0;
			blocker.y = top;
			blocker.size(width, bottom - top);

			blockText.maxWidth((int) width);
			blockText.align(RenderedTextBlock.CENTER_ALIGN);
			blockText.setPos((width - blockText.width()) / 2f, blocker.y + (bottom - blocker.y - blockText.height()) / 2);
		} else {
			bottom = Math.max(height, top);

			blocker.visible = false;
		}

		content.setSize(width, bottom);
	}

	public static class TalentTierPane extends Component {

		private int tier;
		private TalentsPane owner;
		private boolean divineBranch;

		public RenderedTextBlock title;
		ArrayList<TalentButton> buttons;

		ArrayList<Image> stars = new ArrayList<>();
		IconButton random;

		public TalentTierPane(LinkedHashMap<Talent, Integer> talents, int tier, TalentButton.Mode mode){
			this(talents, tier, mode, null);
		}

		public TalentTierPane(LinkedHashMap<Talent, Integer> talents, int tier, TalentButton.Mode mode, TalentsPane owner){
			this(talents, tier, mode, owner, false);
		}

		public TalentTierPane(LinkedHashMap<Talent, Integer> talents, int tier, TalentButton.Mode mode, TalentsPane owner, boolean divineBranch){
			super();

			this.tier = tier;
			this.owner = owner;
			this.divineBranch = divineBranch;

			title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(TalentsPane.class, "tier", tier)), 9);
			title.hardlight(Window.TITLE_COLOR);
			add(title);

			if (mode == TalentButton.Mode.UPGRADE) {
				setupStars();
				if ((!SPDSettings.autoTalentPlan() || divineBranch) && (divineBranch ? Dungeon.hero.divineTalentPointsAvailable(tier) : Dungeon.hero.talentPointsAvailable(tier)) > 0){

					random = new IconButton(Icons.SHUFFLE.get()){
						@Override
						protected void onClick() {
							super.onClick();
							GameScene.show(new WndOptions(
									Icons.SHUFFLE.get(),
									Messages.get(TalentsPane.class, "random_title"),
									Messages.get(TalentsPane.class, "random_sure"),
									Messages.get(TalentsPane.class, "random_yes"),
									Messages.get(TalentsPane.class, "random_one"),
									Messages.get(TalentsPane.class, "random_no")) {
								@Override
								protected void onSelect(int index) {
									super.onSelect(index);
									//safety check to ensure previous UI is still there
									if (TalentTierPane.this.parent == null){
										return;
									}
									if (index == 0 || index == 1){
										while ((divineBranch ? Dungeon.hero.divineTalentPointsAvailable(tier) : Dungeon.hero.talentPointsAvailable(tier)) > 0){
											TalentButton button = Random.element(buttons);
											if (Dungeon.hero.pointsInTalent(button.talent, divineBranch) < button.talent.maxPoints()){
												button.upgradeTalent();
												if (index == 1){
													break;
												}
											}
										};
										setupStars();
										TalentTierPane.this.layout();
									}
								}
							});
						};

						@Override
						public void update() {
							if (Dungeon.hero.lvl >= 3 && Statistics.qualifiedForRandomVictoryBadge){
								icon.tint(1, 1, 1, (float)Math.abs(Math.cos(1.5f*Math.PI*Game.timeTotal)/2f));
							}
							super.update();
						}
					};
					add(random);
				}
			}

			buttons = new ArrayList<>();
			for (Talent talent : talents.keySet()){
				TalentButton btn = new TalentButton(tier, talent, talents.get(talent), mode, divineBranch){
					@Override
					public void upgradeTalent() {
						super.upgradeTalent();
						if (parent != null) {
							setupStars();
							TalentTierPane.this.layout();
							if (TalentTierPane.this.owner != null) TalentTierPane.this.owner.refreshAllPanes();
						}
					}
				};
				buttons.add(btn);
				add(btn);
			}

		}

		private void setupStars(){
			if (!stars.isEmpty()){
				for (Image im : stars){
					im.killAndErase();
				}
				stars.clear();
			}

			int totStars = Talent.tierLevelThresholds[tier+1] - Talent.tierLevelThresholds[tier] + (divineBranch ? Dungeon.hero.divineBonusTalentPoints(tier) : Dungeon.hero.bonusTalentPoints(tier));
			int openStars = divineBranch ? Dungeon.hero.divineTalentPointsAvailable(tier) : Dungeon.hero.talentPointsAvailable(tier);
			int usedStars = divineBranch ? Dungeon.hero.divineTalentPointsSpent(tier) : Dungeon.hero.talentPointsSpent(tier);
			for (int i = 0; i < totStars; i++){
				Image im = new Speck().image(Speck.STAR);
				stars.add(im);
				add(im);
				if (i >= openStars && i < (openStars + usedStars)){
					im.tint(0.75f, 0.75f, 0.75f, 0.9f);
				} else if (i >= (openStars + usedStars)){
					im.tint(0f, 0f, 0f, 0.9f);
				}
			}

			if (random != null && openStars == 0){
				random.killAndErase();
				random.destroy();
				random = null;
			}
		}

		@Override
		protected void layout() {
			super.layout();

			int regStars = Talent.tierLevelThresholds[tier+1] - Talent.tierLevelThresholds[tier];

			float titleWidth = title.width();
			titleWidth += 2 + Math.min(stars.size(), regStars)*6;
			title.setPos(x + (width - titleWidth)/2f, y);

			float left = title.right() + 2;

			float starTop = title.top();
			if (regStars < stars.size()) starTop -= 2;

			for (Image star : stars){
				star.x = left;
				star.y = starTop;
				PixelScene.align(star);
				left += 6;
				regStars--;
				if (regStars == 0){
					starTop += 6;
					left = title.right() + 2;
				}
			}

			if (random != null){
				random.setRect(width - 16, y-2, 16, 14);
			}

			float gap = (width - buttons.size()*TalentButton.WIDTH)/(buttons.size()+1);
			left = x + gap;
			for (TalentButton btn : buttons){
				btn.setPos(left, title.bottom() + 4);
				PixelScene.align(btn);
				left += btn.width() + gap;
			}

			height = buttons.get(0).bottom() - y;

		}

		void refreshTierDisplay() {
			if (Dungeon.hero != null) {
				Dungeon.hero.pruneStaleTalentAutoPlanEntries( tier );
			}
			for (TalentButton b : buttons) {
				b.syncFromHero();
			}
			setupStars();
			layout();
		}

	}
}
