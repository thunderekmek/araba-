package me.aap.fermata.ui.view;

import static androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
import static androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET;

import android.content.res.Configuration;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import me.aap.fermata.R;

/**
 * Telefon yatay tutulduğunda dikey alanı geri kazanır. Uygulama yön değişikliğinde yeniden
 * kurulmadığı için (configChanges) ayrı bir layout-land dosyası devreye girmez; bu sınıf aynı
 * görünümlerin kısıtlarını yerinde değiştirir.
 *
 * Yatayda alt menü (Ana sayfa / Ayarlar), başlık çubuğunun altında ayrı satır olmak yerine
 * aynı satırda, sağda durur.
 */
public final class PhoneLandscapeShell {
	private static final int TAG_KEY = R.id.phone_bottom_menu;
	private static final int MENU_ITEM_WIDTH_DP = 96;

	private PhoneLandscapeShell() {
	}

	public static boolean isLandscape(Configuration config) {
		return (config != null) && (config.orientation == Configuration.ORIENTATION_LANDSCAPE);
	}

	public static void apply(@Nullable View root, boolean landscape) {
		if ((root instanceof ConstraintLayout) && changed(root, landscape)) {
			applyShell((ConstraintLayout) root, landscape);
		}
	}

	private static boolean changed(View v, boolean landscape) {
		Object last = v.getTag(TAG_KEY);
		if (Boolean.valueOf(landscape).equals(last)) return false;
		v.setTag(TAG_KEY, landscape);
		return true;
	}

	private static void applyShell(ConstraintLayout root, boolean landscape) {
		View toolBar = root.findViewById(R.id.tool_bar);
		View menu = root.findViewById(R.id.phone_bottom_menu);
		if ((toolBar == null) || (menu == null)) return;

		ConstraintLayout.LayoutParams tbLp = lp(toolBar);
		ConstraintLayout.LayoutParams menuLp = lp(menu);

		if (landscape) {
			// Başlık çubuğu ve alt menü aynı satırı paylaşır.
			tbLp.bottomToTop = UNSET;
			tbLp.bottomToBottom = PARENT_ID;
			tbLp.endToEnd = UNSET;
			tbLp.endToStart = R.id.phone_bottom_menu;

			menuLp.startToStart = UNSET;
			menuLp.width = dp(root, MENU_ITEM_WIDTH_DP * menuItemCount(menu));
			menuLp.topToTop = R.id.tool_bar;
			menuLp.bottomToBottom = R.id.tool_bar;
		} else {
			tbLp.bottomToBottom = UNSET;
			tbLp.bottomToTop = R.id.phone_bottom_menu;
			tbLp.endToStart = UNSET;
			tbLp.endToEnd = PARENT_ID;

			menuLp.topToTop = UNSET;
			menuLp.startToStart = PARENT_ID;
			menuLp.width = 0;
			menuLp.bottomToBottom = PARENT_ID;
		}
		toolBar.setLayoutParams(tbLp);
		menu.setLayoutParams(menuLp);
	}

	private static int menuItemCount(View menu) {
		if (menu instanceof com.google.android.material.navigation.NavigationBarView nav) {
			int n = nav.getMenu().size();
			if (n > 0) return n;
		}
		return 2;
	}

	private static ConstraintLayout.LayoutParams lp(View v) {
		ViewGroup.LayoutParams p = v.getLayoutParams();
		return (ConstraintLayout.LayoutParams) p;
	}

	private static int dp(View v, int dp) {
		return Math.round(dp * v.getResources().getDisplayMetrics().density);
	}
}
