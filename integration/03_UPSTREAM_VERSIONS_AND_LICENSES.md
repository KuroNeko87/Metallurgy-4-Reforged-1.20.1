# Upstream versions and licences

| Mod | Source commit analysed | Licence | Artifact |
|---|---|---|---|
| JEI | `ee04bd0` (branch 1.20.1) | MIT | `mezz.jei:jei-1.20.1-*:15.20.0.130` (unchanged) |
| Farmer's Delight | `e854d56` (branch 1.20) | MIT | `curse.maven:farmers-delight-398521:7596353` (1.2.10), compileOnly |
| LSO | `165960e` (branch 1.20.1, 2.4.7) | mods.toml: "GNU General Public License v3.1" (sic) | `curse.maven:legendary-survival-overhaul-840254:7466352`, runtime only with `-PwithIntegrations` |

- FD knife textures are recoloured from FD's `iron_knife.png` (MIT). Licence text: `tools/farmersdelight/LICENSE-FarmersDelight`,
  shipped as `META-INF/licenses/FarmersDelight-MIT.txt`, credited in `NOTICE.txt`.
- No LSO code or assets are used; Metallurgy only ships its own JSON in LSO's documented format.
