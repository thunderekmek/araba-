package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import me.aap.fermata.R;
import me.aap.fermata.addon.AddonCapability;
import me.aap.fermata.addon.AddonInfo;
import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/** Shared visual tokens. Navigation and playback remain owned by the UI shell. */
public final class MediaHubStyle {
	private MediaHubStyle() {
	}

	/* Apple sistem renkleri (iOS koyu mod). */
	public static final int SYSTEM_BLUE = 0xFF0A84FF;
	public static final int SYSTEM_RED = 0xFFFF453A;
	public static final int SYSTEM_PINK = 0xFFFF375F;
	public static final int SYSTEM_ORANGE = 0xFFFF9F0A;
	public static final int SYSTEM_YELLOW = 0xFFFFD60A;
	public static final int SYSTEM_GREEN = 0xFF30D158;
	public static final int SYSTEM_TEAL = 0xFF64D2FF;
	public static final int SYSTEM_INDIGO = 0xFF5E5CE6;
	public static final int SYSTEM_PURPLE = 0xFFBF5AF2;
	public static final int SYSTEM_GRAY = 0xFF8E8E93;

	private static final int CARD_RADIUS = 20;
	private static final int FEATURED_RADIUS = 26;
	private static final int ICON_RADIUS = 12;
	private static final int FOCUS_STROKE = 3;

	public static int destinationAccent(int destination) {
		if (destination == R.id.folders_fragment) return SYSTEM_BLUE;
		if (destination == R.id.favorites_fragment) return SYSTEM_PINK;
		if (destination == R.id.recent_fragment) return SYSTEM_GRAY;
		if (destination == R.id.playlists_fragment) return SYSTEM_INDIGO;
		if (destination == R.id.dashboard_mirror_action) return SYSTEM_PURPLE;
		AddonInfo info = AddonManager.get().getAddonInfo(destination);
		if (info != null) {
			if (info.hasCapability(AddonCapability.TV)) return SYSTEM_BLUE;
			if (info.hasCapability(AddonCapability.YOUTUBE)) return SYSTEM_RED;
			if (info.hasCapability(AddonCapability.RADIO)) return SYSTEM_ORANGE;
			if (info.hasCapability(AddonCapability.PODCAST)) return SYSTEM_PURPLE;
			if (info.hasCapability(AddonCapability.AUDIOBOOK)) return SYSTEM_INDIGO;
			if (info.hasCapability(AddonCapability.WEB)) return SYSTEM_TEAL;
			if (info.hasCapability(AddonCapability.STREMIO)) return SYSTEM_INDIGO;
		}
		return SYSTEM_BLUE;
	}

	public static int routeAccent(MainActivityDelegate activity) {
		return destinationAccent(activity.getActiveNavItemId());
	}

	/** Düz, kenarlıksız iOS kartı; odakta sistem mavisi halka. */
	public static Drawable card(Context context, int accent, boolean featured) {
		int radius = featured ? FEATURED_RADIUS : CARD_RADIUS;
		StateListDrawable states = new StateListDrawable();
		states.addState(new int[]{android.R.attr.state_focused}, surface(context, radius, true, false));
		states.addState(new int[]{android.R.attr.state_selected}, surface(context, radius, false, true));
		states.addState(new int[]{android.R.attr.state_activated}, surface(context, radius, false, true));
		states.addState(new int[0], surface(context, radius, false, false));
		return ripple(context, states, radius);
	}

	/** Ana ekrandaki büyük kısayollar: düz kart, CarPlay'deki gibi. */
	public static Drawable launcher(Context context, int accent) {
		return card(context, accent, true);
	}

	/** Uygulama simgesi gibi dolu, renkli yuvarlatılmış kare. */
	public static Drawable badge(Context context, int accent) {
		GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{ColorUtils.blendARGB(accent, 0xFFFFFFFF, .12F), accent});
		shape.setCornerRadius(dp(context, ICON_RADIUS));
		return shape;
	}

	/** Liste öğelerinde, kanal logolarıyla çakışmayan yumuşak simge zemini. */
	public static Drawable softBadge(Context context, int accent) {
		GradientDrawable shape = new GradientDrawable();
		shape.setColor(ColorUtils.setAlphaComponent(accent, 40));
		shape.setCornerRadius(dp(context, ICON_RADIUS));
		return shape;
	}

	private static Drawable ripple(Context context, Drawable content, int radius) {
		GradientDrawable mask = new GradientDrawable();
		mask.setColor(0xFFFFFFFF);
		mask.setCornerRadius(dp(context, radius));
		int pressed = isLight(context) ? 0x1F000000 : 0x2EFFFFFF;
		return new RippleDrawable(ColorStateList.valueOf(pressed), content, mask);
	}

	private static Drawable surface(Context context, int radius, boolean focused, boolean selected) {
		int base = color(context, com.google.android.material.R.attr.colorSecondary, 0xFF1C1C1E);
		int raised = color(context, com.google.android.material.R.attr.colorSecondaryVariant, 0xFF2C2C2E);
		int accent = color(context, androidx.appcompat.R.attr.colorAccent, SYSTEM_BLUE);
		GradientDrawable shape = new GradientDrawable();
		shape.setColor((focused || selected) ? raised : base);
		shape.setCornerRadius(dp(context, radius));
		if (focused) shape.setStroke(Math.round(dp(context, FOCUS_STROKE)), accent);
		return shape;
	}

	private static boolean isLight(Context context) {
		int bg = color(context, android.R.attr.colorBackground, 0xFF000000);
		return ColorUtils.calculateLuminance(bg) > .5;
	}

	public static int color(Context context, int attribute, int fallback) {
		TypedValue value = new TypedValue();
		if (!context.getTheme().resolveAttribute(attribute, value, true)) return fallback;
		if (value.resourceId != 0) return ContextCompat.getColor(context, value.resourceId);
		return value.data;
	}

	private static float dp(Context context, int value) {
		return value * context.getResources().getDisplayMetrics().density;
	}
}
