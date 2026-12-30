# DESIGN.md — Alpine Telemetry & Carpathian Road Cycling

## 1. Visual World & Mood
Inspirat din estetica **Rapha**, **Hammerhead Karoo** și cartografia topografică elvețiană: claritate editorială pe fundal mineral cald, combinată cu instrumente de telemetrie precisă cu font monospațiat și contraste curate.

## 2. Color System
- **Canvas Primary (`--bg-canvas`)**: `#F5F3EE` (Alabaster Stone)
- **Surface Elevated (`--bg-surface`)**: `#FFFFFF` (Crisp Card Surface)
- **Surface Muted (`--bg-muted`)**: `#EBE7DE` (Stone Secondary)
- **Ink Primary (`--ink-primary`)**: `#121417` (Deep Tarmac)
- **Ink Secondary (`--ink-secondary`)**: `#525866` (Slate Route)
- **Brand Primary (`--accent-pine`)**: `#1B4332` (Carpathian Pine)
- **Brand Action (`--accent-orange`)**: `#E85D04` (High-Vis Peloton Orange)
- **Telemetry Verified (`--accent-emerald`)**: `#0D9488` (Teal Signal)
- **Borders (`--border-subtle`)**: `rgba(18, 20, 23, 0.10)`

### Semantic Status & Difficulty Tokens
- `EASY`: `#15803D` / `#DCFCE7`
- `MEDIUM`: `#0369A1` / `#E0F2FE`
- `HARD`: `#B45309` / `#FEF3C7`
- `PRO`: `#BE123C` / `#FFE4E6`
- `ACTIVE`: `#0D9488` / `#CCFBF1`
- `COMPLETED`: `#1D4ED8` / `#DBEAFE`
- `CANCELLED`: `#525866` / `#E5E7EB`

## 3. Typography
- **Display / Headings**: `'Syne'`, `'Space Grotesk'`, sans-serif — titluri compacte cu `letter-spacing: -0.025em`.
- **UI Body**: `'Plus Jakarta Sans'`, system-ui, sans-serif — lizibilitate optimă la `15px–16px`.
- **Telemetry / Monospace**: `'JetBrains Mono'`, monospace cu `font-variant-numeric: tabular-nums` obligatoriu pe toate cifrele (`km`, `m D+`, `km/h`, cronometre, statusuri HTTP și timestamp-uri).

## 4. Layout & Architecture
- **Header Sticky**: Navigare clară, badge de rol curent, comutare rapidă de demo (`USER` / `ADMIN`) și buton Auth.
- **Hero Editorial Asimetric**: Mesaj principal + card de telemetrie live cu linii topografice SVG discrete.
- **Feature Showcase Grid**: Carduri aerisite cu pictograme vectoriale și filtre pe categorie.
- **Challenge Operations Board**: Bară de filtre + grid responsiv de carduri cu bară de progres și cronometru live per provocare.
- **Slide-Over Detail Drawer**: Istoric ture și formular de logare kilometri fără părăsirea paginii.
- **Live API & Security Telemetry Bar**: Bară inferioară colapsabilă pentru inspecția cererilor `fetch` asincrone și a răspunsurilor `ProblemDetail`.
