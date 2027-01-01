# Phase 21 — Layout Factory

## Objective

Allow developers to introduce a new layout using existing components and rendering capabilities by adding a single Java class, without modifying or consulting existing layout implementations.

The API should allow developers to describe their intended layout without manually calculating pixel geometry.

## 21.1 — Reference geometry

Support two mutually exclusive ways of defining reference geometry.

**Aspect ratio with a controlling axis**

```java
aspectRatio(3, 2, WIDTH);
aspectRatio(4, 5, WIDTH);
aspectRatio(4, 3, HEIGHT);
```

- `WIDTH` measures the composition width and derives the height.
- `HEIGHT` measures the composition height and derives the width.

**Explicit reference dimensions**

```java
referenceSize(1072, 712);
```

Both approaches establish the natural layout geometry. Runtime resizing remains independent.

## 21.2 — Component dimensions

- Components provide shared default reference dimensions, initially based on Landscape.
- Layouts can optionally override exposed dimensions through relative scaling or signed adjustments.
- Component internals remain the responsibility of the component.
- Eliminate redundant layout-specific dimension declarations.

### Dimension overrides

Support two complementary mechanisms:

```java
sidebarWidthScale(1.2);   // Increase width by 20%
sidebarWidthDelta(12);    // Add 12 reference pixels
sidebarWidthDelta(-8);    // Subtract 8 reference pixels
```

Both overrides can be combined, using the following calculation:

```java
referenceWidth = defaultWidth * scale + delta;
```

- Scale defaults to `1.0`.
- Delta defaults to `0`.
- Overrides apply before viewport and GUI scaling.
- The resulting reference dimension must be positive.
- Follow the same `Scale` and `Delta` naming convention for other exposed component dimensions.

Developers only declare deviations from the shared defaults. The layout engine automatically incorporates the resulting dimensions into reference geometry and runtime calculations.

## 21.3 — Sidebar geometry

- Sidebar width comes from its default or layout override.
- Sidebar height follows its containing row.
- Internal section heights are derived proportionally from the resolved reference height.
- Preserve GUI scaling, rounding compensation and vertical glue behaviour.
- Keep artwork positioning and interaction geometry internal to the sidebar.

## 21.4 — Composition

Retain the existing composition vocabulary:

```java
row()
column()
expand()
setContent()
```

Chat and log have no independent reference dimensions. They occupy the available space established by the composition.

The scorebar retains its intrinsic height according to its presentation. Its width follows the composition.

## 21.5 — Layout definitions

Each layout owns its:

- Display name and persistent identifier.
- Pitch orientation.
- Reference geometry.
- Optional component overrides.
- Component composition.
- Resize, scaling and divider policies.
- Required rendering presentation choices.

Required declarations should be explicit and optional behaviour should have documented defaults.

## 21.6 — Factory and runtime integration

- Replace the `ClientLayout` enum with a common layout contract.
- Discover implementations through existing project infrastructure.
- Keep layout definitions independent of Swing initialization.
- Retain shared runtime layout management.
- Automatically integrate discovered layouts with selection, preview, cancellation and persistence.
- Remove centralized registration and layout identity checks.

## 21.7 — Existing layout migration

Initial geometry targets:

| Layout    | Pitch      | Ratio | Controlling axis | Approximate reference size |
| --------- | ---------- | ----- | ---------------- | -------------------------- |
| Landscape | Horizontal | 3:2   | Width            | 1072 × 715                 |
| Portrait  | Vertical   | 4:5   | Width            | 782 × 978                  |
| Square    | Vertical   | 4:3   | Height           | 1043 × 782                 |

Minor dimensional adjustments are acceptable to accommodate standard aspect ratios.

Preserve existing persisted identifiers and runtime behaviour.

Wide migration will be considered separately without redesigning its composition.

## 21.8 — Validation

- Reference geometry and component allocation.
- GUI scaling and continuous resizing.
- Divider behaviour and flexible resizing.
- Sidebar rendering and interaction.
- Layout switching, preview and persistence.
- Adding a test layout through a single Java class.

## Outstanding design decisions

- Exact developer-facing API.
- Component override syntax and supported measurements.
- Sidebar width defaults and overrides.
- Scorebar and replay presentation selection.
- Validation of incompatible geometry declarations.
- Implementation and migration order.

**Acceptance criterion:** A developer can define a complete layout using only the layout API and its documentation, without calculating pixel dimensions or modifying existing production files.
