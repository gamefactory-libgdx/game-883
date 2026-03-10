# Star Blaster – Figma AI Design Brief

---

## 1. Art Style & Color Palette

**Star Blaster** uses a **retro-futuristic pixel-art aesthetic** with bold, arcade-inspired visuals and smooth gradient overlays for depth. The primary palette consists of deep space blacks (#0A0E27), electric cyan (#00D9FF), vibrant magenta (#FF006E), and rich purples (#6A0572), creating a neon-on-dark sci-fi atmosphere reminiscent of 1980s arcade cabinets. Accent colors include bright lime green (#39FF14) for UI success states and warning orange (#FF8C00) for danger/boss indicators. Typography uses **bold, geometric sans-serif fonts** (weight: 700–900) with tight letter spacing to convey speed and urgency; headers feel authoritative and futuristic, while body text remains crisp and readable at small sizes. All UI elements feature subtle glows and hard-edged shadows to enhance the arcade energy without sacrificing clarity.

---

## 2. App Icon — icon_512.png (512×512px)

**Background:** Linear gradient from #0A0E27 (top-left) to #1a1a3f (bottom-right) with a radial glow of #6A0572 (50% opacity) centered at (256, 256), creating depth and dimension.

**Central Symbol:** A stylized starship silhouette (pointed nose cone, swept-back wings) in solid #00D9FF, positioned dead-center. The ship is mid-ascent at a slight upward angle, with two trailing energy streaks in #FF006E and #39FF14 flowing downward behind it, suggesting motion and firepower.

**Glow & Shadow Effects:** Inner shadow (dark #0A0E27, 8px blur) around the ship's perimeter; outer glow (cyan #00D9FF, 12px blur) radiating from the ship's body; additional small lens flare highlights (#FFFFFF, 2px, 40% opacity) on the ship's cockpit and wingtips for polish.

**Overall Mood:** Energetic, iconic, instantly recognizable as a shoot-em-up arcade game. The icon reads clearly at 48px and smaller, with the glowing ship standing out against the dark gradient background.

---

## 3. Backgrounds (480×854 portrait)

**Background Files Required:**
- backgrounds/bg_main.png (Main Menu)
- backgrounds/bg_asteroid_belt.png (Sector 1)
- backgrounds/bg_nebula.png (Sector 2)
- backgrounds/bg_homeworld.png (Sector 3)

---

### backgrounds/bg_main.png
A sweeping cosmic vista dominated by #0A0E27 with a gradient fade to #1a1a3f at the bottom. Scattered white stars (varying opacity, 1–3px dots) across the upper two-thirds create depth; a faint horizontal band of purple nebula haze (#6A0572, 15% opacity) stretches across the middle third. Subtle diagonal streaks of cyan light (#00D9FF, 8% opacity) suggest movement and energy flowing downward, framing the screen for title/button placement. The overall effect is calm but charged, inviting players into a living universe.

---

### backgrounds/bg_asteroid_belt.png
A dense, rocky field in shades of gray (#3A3A4A) and brown (#5A4A3A) with irregular jagged shapes suggesting floating asteroids and space debris. The background is layered: a darker stratum (#2A2A3A) in the distance, mid-ground clusters of medium-gray rocks (#4A4A5A), and foreground large angular boulders (dark #1A1A2A with highlights in #6A6A7A). Sparse cyan accent lighting (#00D9FF, 10% opacity) glints off select asteroid edges, hinting at an unseen star. A faint horizontal scrolling pattern of darker stripes (#1A1A2A) suggests slow parallax motion, reinforcing the sector's industrial, chaotic aesthetic.

---

### backgrounds/bg_nebula.png
A dreamlike cosmic cloud field dominated by swirling purples (#6A0572), magentas (#FF006E faded to 20% opacity), and deep indigos (#2A1a4A). Soft, organic cloud shapes layer across the entire screen with blurred edges, creating a sense of depth and mystery. Bright cyan accents (#00D9FF, 25% opacity) pierce through the clouds like distant stars or cosmic energy, concentrated toward the top-right corner. A subtle radial gradient emanates from the center, darkening toward all edges to focus attention on gameplay. The texture feels ethereal and dreamlike, less hostile than the asteroid belt but visually more disorienting.

---

### backgrounds/bg_homeworld.png
A menacing alien metropolis or war-torn planet surface rendered in deep blacks (#0A0E27) and sickly green tones (#39FF14 faded to 30% opacity). Geometric silhouettes of alien structures (pyramids, spires, angular fortresses) dominate the lower third and extend upward, outlined in bright lime green (#39FF14) with warning-orange accents (#FF8C00, 20% opacity). Pulsing energy nodes (circles of #FF006E, 40% opacity) dot the landscape, suggesting a living, hostile world. The upper half transitions to a dark sky (#1a1a3f) with toxic green clouds. The mood is ominous and claustrophobic, preparing players for maximum difficulty and the final boss confrontation.

---

## 4. UI Screens (480×854 portrait)

### main_menu.png
Uses **backgrounds/bg_main.png** as the backdrop. The screen title "STAR BLASTER" is positioned in the upper-third, rendered in bold geometric sans-serif (weight: 800+), color #00D9FF with a thin #FF006E outline (2px) and a soft cyan glow (8px blur, 50% opacity). A centered starship silhouette (small, ~80px tall) appears below the title in #FF006E, suggesting the player's ship. Four action buttons stack vertically in the lower half (centered, with 20px spacing): "PLAY" (#00D9FF, solid background), "SHOP" (#39FF14, solid background), "LEADERBOARD" (#FF006E, solid background), "SETTINGS" (#6A0572, solid background). Each button is wide (~280px) and tall (~50px) with rounded corners. A subtle version/copyright text appears at the very bottom in small gray (#6A6A7A, 10pt). The overall layout is clean, symmetrical, and arcade-bold.

---

### sector_select.png
Uses **backgrounds/bg_main.png**. A centered header "SELECT SECTOR" in cyan (#00D9FF, weight 800) sits in the top quarter. Three large sector cards are displayed vertically (or in a 1-column layout), each ~380px wide and ~120px tall, with a semi-transparent dark overlay (#0A0E27, 70% opacity) and a colored left border stripe (10px wide): (1) "Asteroid Belt" with border #FFB700, background shows a small preview of rocky terrain; (2) "Nebula" with border #6A0572, small swirling purple clouds preview; (3) "Homeworld" with border #FF006E, small ominous green silhouette preview. Each card displays its title (white, weight 700), a brief difficulty/description line (gray, smaller font), and a "PLAY" button (smaller, ~80px wide, positioned right-aligned on the card). A "BACK" button sits at the bottom-center in purple (#6A0572). A small "Resume" indicator appears on the sector with in-progress data (if any), in orange (#FF8C00, small label).

---

### game_asteroid_belt.png
Uses **backgrounds/bg_asteroid_belt.png**. The player's starship appears at the bottom-center, rendered as a small cyan silhouette (#00D9FF, ~50px tall). Enemy formations descend from the top in tight grid patterns, each alien rendered in bright magenta (#FF006E) or green (#39FF14). A minimal top HUD bar displays (left to right): current score (white text, "Score: 12450"), sector name ("ASTEROID BELT" in cyan, #00D9FF, weight 700), and remaining health/shield (simple bar or icon in orange #FF8C00). A faint circular target reticle follows the player ship's horizontal position, centered below it in cyan (#00D9FF, 20% opacity, ~40px diameter). Tapped bullets appear as small cyan streaks (#00D9FF) moving upward. Enemy projectiles are small orange (#FF8C00) or magenta (#FF006E) dots with brief trails. No menu buttons visible during active gameplay; a small pause icon (gear, non-clickable label) appears top-right as a visual hint.

---

### game_nebula.png
Uses **backgrounds/bg_nebula.png**. Layout mirrors **game_asteroid_belt.png**: player ship at bottom-center in cyan (#00D9FF), enemies descending in purple (#6A0572) and magenta (#FF006E) formations. The top HUD mirrors the asteroid belt (Score, "NEBULA" sector name in cyan, health bar in orange). Enemy projectiles are now larger, slower, and more visually distinct (purple with magenta glow, #FF006E outline). Environmental hazards—nebula clouds or energy bursts—occasionally spawn as semi-transparent purple obstacles (#6A0572, 40% opacity, geometric shapes). Bullets appear slightly slower to reflect this sector's more methodical pacing. A swirling visual effect subtly animates the background throughout gameplay to suggest cosmic drift.

---

### game_homeworld.png
Uses **backgrounds/bg_homeworld.png**. Player ship at bottom-center, now more prominent and rendered in bright cyan (#00D9FF) against the hostile green landscape. Enemies descend in dense, aggressive formations—aliens in lime green (#39FF14) and orange (#FF8C00), more numerous than prior sectors. Top HUD displays score (white), "HOMEWORLD" in orange (#FF8C00, weight 800 to signal danger), and health bar in orange (#FF8C00, more prominent due to increased difficulty). Enemy projectiles are larger, faster orange (#FF8C00) and green (#39FF14) streaks. Environmental hazards (toxic clouds, energy walls) appear more frequently in bright lime green (#39FF14, 50% opacity). The screen feels claustrophobic and chaotic, with visual emphasis on survival rather than scoring.

---

### game_boss_asteroid.png
Uses **backgrounds/bg_asteroid_belt.png** with a darkened overlay (black, 20% opacity). A massive alien boss ship dominates the upper two-thirds—a geometric, multi-armed creature in magenta (#FF006E) and cyan accents (#00D9FF), roughly 200px tall, with animated weak points (small glowing circles in yellow #FFFF00) scattered across its body. Boss projectiles are large, slow, clearly telegraphed orange (#FF8C00) spheres with trailing glow. The top HUD now shows "BOSS: ASTEROID SENTINEL" (magenta, weight 800) and a dedicated boss health bar (wide, red #FF0000 with dark outline, positioned center-top). Player ship remains at bottom-center. Particle effects (cyan and magenta) explode from the boss when hit. The overall mood is intense but fair—the boss is visually distinct and readable.

---

### game_boss_nebula.png
Uses **backgrounds/bg_nebula.png** with slight darkening. A second boss design—a swirling, octopus-like entity in purple (#6A0572) and magenta (#FF006E), more organic than the asteroid boss, ~220px tall. Weak points glow in cyan (#00D9FF). Projectiles are slower, larger purple spheres with magenta trails, suggesting cosmic energy rather than metal. Top HUD displays "BOSS: NEBULA LEVIATHAN" (purple, weight 800) and a large health bar (purple background, magenta fill). The boss animation subtly warps and undulates to suggest alien biology. Particle effects are purples and cyans, softer than the asteroid boss. The player ship is in cyan at the bottom.

---

### game_boss_homeworld.png
Uses **backgrounds/bg_homeworld.png** with darkened overlay (black, 25% opacity). The final boss is a towering war machine or alien overlord in green (#39FF14) and orange (#FF8C00), the tallest yet (~240px), with multiple turrets, antenna, and glowing weak points in yellow (#FFFF00). Projectiles are aggressive, fast orange (#FF8C00) bolts with bright trails. Top HUD displays "BOSS: WARLORD" (orange, weight 900, largest text) and an extra-wide health bar (dark background, orange/red fill, ~360px wide) positioned center-top. Environmental hazards (green toxic clouds) continue spawning around the boss arena. Explosion particles are orange, green, and white, creating a chaotic visual field. The screen feels dangerous and climactic—the final gauntlet before victory.

---

### game_over.png
Uses a dark overlay of **backgrounds/bg_main.png** (black, 60% opacity) as the backdrop. A large centered "GAME OVER" header (white, weight 900, #FFFFFF) dominates the upper-third. Below it: (1) "FINAL SCORE" label in cyan (#00D9FF), followed by a large score number in bright yellow (#FFFF00, weight 800); (2) "STARS EARNED: +250" in magenta (#FF006E); (3) "BEST: 45600" in smaller gray text (#6A6A7A). Three action buttons stack vertically in the lower half (centered, ~280px wide, 50px tall): "RETRY" (cyan #00D9FF), "SHOP" (green #39FF14), "MENU" (purple #6A0572). A small sector/difficulty indicator appears above the buttons (e.g., "Asteroid Belt – Normal"). A subtle animation or glow pulses on the score number to draw attention.

---

### upgrade_screen.png
Uses **backgrounds/bg_main.png** as backdrop. Header "SHIP SKINS" in cyan (#00D9FF, weight 800) sits top-center. A wallet display appears top-right: "STARS: 1250" (yellow #FFFF00, bold). Below the header, a grid of 2–3 columns displays ship skin cards (~150px square each), each showing: (1) a small rendered ship preview (colored silhouette, e.g., cyan default, red, gold, neon pink); (2) skin name below preview (white, small); (3) price in stars (yellow #FFFF00) or "OWNED" label (green #39FF14); (4) a small "EQUIP" or "BUY" button (varies by ownership state). A "BACK" button sits at the bottom-center in purple (#6A0572). The layout feels like a shop—clean, grid-based, with clear CTA buttons.

---

### leaderboard_screen.png
Uses **backgrounds/bg_main.png** as backdrop. Header "TOP SCORES" in cyan (#00D9FF, weight 800) at the top. A vertical table displays 10 ranked entries (rows, ~60px tall each) with columns: (1) rank number (white, weight 800, e.g., "1", "2"); (2) player name (white or gray, e.g., "Player1", "You"); (3) score (yellow #FFFF00, right-aligned); (4) tiny icon or badge for sector/difficulty (optional, small icon or color dot). Rows alternate subtle background opacity (every other row slightly lighter) to aid readability. The player's own score is highlighted with a bright cyan border (#00D9FF, 2px) or different background (subtle glow). A "BACK" button sits at the bottom-center in purple (#6A0572). The overall aesthetic is arcade-scoreboard style—bold, readable, celebratory.

---

### settings_screen.png
Uses **backgrounds/bg_main.png** as backdrop. Header "SETTINGS" in cyan (#00D9FF, weight 800) at top-center. A vertical list of options appears below, each ~70px tall: (1) "MUSIC" (white label, left-aligned) with a toggle switch (circular, in top-right corner of row, on/off state clear); (2) "SOUND EFFECTS" (white label) with toggle; (3) "DIFFICULTY" (white label) with three radio-button-style selectors inline (EASY, NORMAL, HARD in small caps, current selection highlighted in cyan #00D9FF); (4) "CREDITS" (white label, slightly different styling to indicate it's a link/button). Each option row has a subtle background (#0A0E27, 40% opacity) and light separator lines (#6A0572, 20% opacity) between rows. A "BACK" button sits at the bottom-center in purple (#6A0572). The layout is clean, vertical, and mobile-friendly with large touch targets.

---

## 5. Export Checklist

- icon_512.png (512×512)
- backgrounds/bg_main.png (480×854)
- backgrounds/bg_asteroid_belt.png (480×854)
- backgrounds/bg_nebula.png (480×854)
- backgrounds/bg_homeworld.png (480×854)
- main_menu.png (480×854)
- sector_select.png (480×854)
- game_asteroid_belt.png (480×854)
- game_nebula.png (480×854)
- game_homeworld.png (480×854)
- game_boss_asteroid.png (480×854)
- game_boss_nebula.png (480×854)
- game_boss_homeworld.png (480×854)
- game_over.png (480×854)
- upgrade_screen.png (480×854)
- leaderboard_screen.png (480×854)
- settings_screen.png (480×854)

**Total: 17 files**
