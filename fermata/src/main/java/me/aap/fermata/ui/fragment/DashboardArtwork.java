package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.graphics.ColorUtils;

/**
 * Apple (CarPlay) tarzı kart görseli: renkli, yuvarlatılmış kare içinde beyaz vektör simge.
 * Eski sürüm simgeleri bir JPEG ekran görüntüsünden kesiyordu; bu sınıf yalnızca vektör çizer.
 */
public final class DashboardArtwork extends Drawable {
	private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF tile = new RectF();
	@Nullable private final Drawable glyph;
	private final int accent;
	private final float density;
	private int alpha = 255;

	private DashboardArtwork(Context context, @DrawableRes int glyphRes, int accent) {
		Drawable d = (glyphRes == 0) ? null : AppCompatResources.getDrawable(context, glyphRes);
		if (d != null) {
			d = d.mutate();
			d.setTintList(null);
			d.setTint(0xFFFFFFFF);
		}
		glyph = d;
		this.accent = accent;
		density = context.getResources().getDisplayMetrics().density;
	}

	/** Büyük kartın üst bölümü: solda renkli simge karesi, geri kalanı boş (kart zemini görünür). */
	public static Drawable hero(Context context, @DrawableRes int glyphRes, int accent) {
		return new DashboardArtwork(context, glyphRes, accent);
	}

	/** Kompakt kartlar artık ortak vektör simge + rozet yolunu kullanır. */
	@Nullable
	public static Drawable icon(Context context, int destination,
			@Nullable AddonUiMetadata.Role role) {
		return null;
	}

	@Override
	public void draw(@NonNull Canvas canvas) {
		float h = getBounds().height();
		float size = Math.min(72 * density, h * .62F);
		float left = getBounds().left + 22 * density;
		float top = getBounds().top + Math.min(22 * density, (h - size) / 2F);
		tile.set(left, top, left + size, top + size);
		paint.setShader(new LinearGradient(0, tile.top, 0, tile.bottom,
				ColorUtils.blendARGB(accent, 0xFFFFFFFF, .14F), accent, Shader.TileMode.CLAMP));
		paint.setAlpha(alpha);
		float r = size * .26F;
		canvas.drawRoundRect(tile, r, r, paint);
		if (glyph != null) {
			int inset = Math.round(size * .2F);
			glyph.setBounds(Math.round(tile.left) + inset, Math.round(tile.top) + inset,
					Math.round(tile.right) - inset, Math.round(tile.bottom) - inset);
			glyph.setAlpha(alpha);
			glyph.draw(canvas);
		}
	}

	@Override public void setAlpha(int alpha) { this.alpha = alpha; invalidateSelf(); }
	@Override public void setColorFilter(@Nullable ColorFilter filter) {
		paint.setColorFilter(filter);
		invalidateSelf();
	}
	@Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
