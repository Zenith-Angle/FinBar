"""Run from the repository root with resvg-py installed."""
from pathlib import Path
from resvg_py import svg_to_bytes
fish = [
 ('#86F5E0','M42 51 Q36 41 26 43 Q23 44 26 49 L32 56 L28 64 Q26 69 32 67 Q41 64 45 57 Z'),
 ('#FFBD58','M43 45 Q44 33 56 31 L61 40Z'),
 ('#FFFFFF','M38 53 C44 38 59 31 74 37 Q80 40 76 46 C68 60 53 64 38 56Z'),
 ('#BAF3FC','M40 55 Q61 57 77 44 Q66 67 40 56Z'),
 ('#2450CF','M64 42a2.7 2.7 0 1 0 5.4 0a2.7 2.7 0 1 0 -5.4 0'),
 ('#FFAC71','M63 48a2 1.3 0 1 0 4 0a2 1.3 0 1 0 -4 0'),
 ('#47CBE8','M56 50 Q47 50 49 56 Q56 56 57 51Z'),
 ('#FFFFFF','M74 29 Q79 29 79 24 Q79 29 84 29 Q79 29 79 34 Q79 29 74 29'),
 ('#FFFFFF','M34 72a3.3 3.3 0 0 1 3.3 -3.3H71a3.3 3.3 0 0 1 0 6.6H37.3A3.3 3.3 0 0 1 34 72')]
for mono in (False,True):
    paths = ''.join(f'    <path android:fillColor="{c if not mono else "#ffffff"}" android:pathData="{p}" />\n'
                    for i,(c,p) in enumerate(fish) if not mono or i in (0,1,2,7,8))
    Path('res/drawable/'+('mono' if mono else 'fin')+'.xml').write_text(
        '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n'+paths+'</vector>\n')
logo=''.join(f'<path fill="{c}" d="{p}"/>' for c,p in fish)
def svg(box,body):
    return '<svg xmlns="http://www.w3.org/2000/svg" viewBox="'+box+'">'+body+'</svg>'
Path('docs/icon.svg').write_text(svg('14 14 80 80','<rect x="14" y="14" width="80" height="80" rx="20" fill="#2753ED"/>'+logo))
for night in (False,True):
    sky,water,foam,sun,cloud=('#111d51','#3247ad','#213486','#ffdb90','#2a3985') if night else ('#9be4ff','#4681f5','#2654dc','#ffda78','#f4fdff')
    scene=f"""<rect width="400" height="180" fill="{sky}"/>
    <circle cx="298" cy="54" r="29" fill="{sun}"/>
    <path d="M0 85Q20 58 44 70Q71 30 100 72Q119 67 130 86H0M266 88Q285 63 312 76Q336 42 365 72Q391 62 400 69V92H266" fill="{cloud}"/>
    <path d="M0 82Q73 65 132 90T260 90T400 82V180H0Z" fill="{water}"/>
    <path d="M0 95Q90 124 175 101T313 97T400 96V180H0Z" fill="{foam}"/>
    <path d="M0 111 Q71 141 177 113T320 114T400 107V180H0Z" fill="#061d67" opacity=".18"/>
    <g fill="none" stroke="#fff" stroke-width="2.5" stroke-linecap="round" opacity=".8">
    <path d="M107 102h15m-28 6h8m153-9h22m12 10h12M175 90q-2-8-12-9m7 11l-6-1"/>
    <path d="M122 37h12m-6-6v12m114-16h10m-5-5v10M65 124h10m-5-5v10m241 6h10m-5-5v10"/></g>
    <g transform="translate(136 -2) scale(1.24)">{logo.rsplit('<path',1)[0]}</g>"""
    Path('res/drawable-nodpi/'+('moon' if night else 'surf')+'.png').write_bytes(
        svg_to_bytes(svg_string=svg('0 0 400 180',scene),width=1600,height=720))
