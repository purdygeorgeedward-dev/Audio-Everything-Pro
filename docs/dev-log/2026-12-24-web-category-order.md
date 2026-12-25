# Web deck category order — December 24, 2026

George reported that RC-3 still opens Web with News first. Verified RC-3 commit `b5a6943f61701118cd76343755f0974be607fd22`: `WebDeckSections` used the enum declaration order (NEWS before MUSIC), and `WebDeckSites` placed Udio late in the Music list. The requested order was absent from the actual built source.

Changed only the category display order and the Udio row location. Music leads, Suno and Udio are adjacent at its start; remaining categories, URLs, icon keys, enum ordinals and all other site order are retained. Added the explicit regression check at 2–6 columns, including all category headings in order and first row adjacency. Ten source/ordering checks passed, including all 131 unchanged site records. Android build not started; run the unit suite and verify Web on the phone during the next authorized build.
