# ADR 0006 — Adaptive bottom bar and measured content reserve

Date: 2026-12-02. Status: accepted.

## Context
The floating bar was positioned with `navigationBarsPadding()`. OEMs report different bottom insets
for gesture and button navigation: the Pixel reserved a large inset while the Realme reported zero,
so the bar sat flush against the Realme's bottom edge but floated above the gesture area on Pixel.
Separately, screens reserved hard-coded dp constants (104/132/128/120dp). Those values only held for
one density and aspect ratio and produced excessive or insufficient gaps on other devices.

## Decision
Anchor the bar with `WindowInsets.safeDrawing` bottom insets plus a 24dp gap. The horizontal margin
must be on a parent container, not on the `GlassBox` itself, because the glass shader draws over the
whole measured box; putting padding on the box itself made the pill stretch edge-to-edge. Measure the
parent height with `onSizeChanged` on the **outermost** modifier — measuring the inner content made
the reserve too small and left fixed action rows under the bar. Publish the measured height plus a
breathing gap through `LocalBottomBarReserve`; fixed action rows add another 8dp. Every scrollable screen and fixed action row uses
that value via `contentPadding`/`bottomBarReserve()` instead of a hard-coded constant.

## Consequences
The bar sits above the safe area on any device, and content clearance follows the real bar size.
The old `Spacing.BarReserve*` constants are removed. Screenshot gates run at 1x and 2x font scale.
The glass tint/darkness were raised slightly so list content behind the pill stays quiet, and top-bar
titles may wrap to two lines at 2x instead of truncating. Measured on RMX3998: 47dp side margins, 25dp bottom gap; clearance: Home 39dp, phrase stepper 46dp,
Hard detail 43dp, sound-check 25dp.

## Keyboard behaviour
While the IME is visible the floating bar is hidden and `LocalBottomBarReserve` becomes zero; screen
content uses `imePadding()`. This stops the bar and fixed buttons from riding up with the keyboard.

## Edge treatment
The glass engine supplies the pill's outline and tint. `LangBottomBar` previously added its own
white border plus four stacked backgrounds, producing a visible double edge and a flat fill. Those
layers were removed; a single subtle dark fill remains for label contrast.
