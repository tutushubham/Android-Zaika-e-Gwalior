# Vietnam city content: sources and licences

Research for [#12](https://github.com/tutushubham/Android-Zaika-e-Gwalior/issues/12), checked 2026-12-22. Data is in `app/src/main/assets/cities/<cityId>/city.json`; each entry names its source.

## Sources and licences

| Source | Used for | Licence | Duty when we ship |
|---|---|---|---|
| [OpenStreetMap](https://www.openstreetmap.org/copyright), found through Nominatim | Entries whose `source` is an `openstreetmap.org` element: name, address, coordinates; also the pins of trip places whose text has another source | ODbL 1.0 | Show "© OpenStreetMap contributors" with a link to the licence; a changed database that we distribute stays under ODbL |
| English and Vietnamese [Wikipedia](https://en.wikipedia.org/wiki/Wikipedia:Copyrights) | Entries whose `source` is a `wikipedia.org` page: facts, coordinates, some addresses | CC BY-SA 4.0 (text) | `about` is written in our own words; credit the article and licence in About anyway |
| [Wikivoyage](https://en.wikivoyage.org/wiki/Wikivoyage:Copyleft) | Places to stay (areas only) | CC BY-SA 4.0 | Credit and link; same as above |
| [GOV.UK travel advice](https://www.gov.uk/foreign-travel-advice/vietnam/getting-help) | Key numbers | [Open Government Licence v3.0](https://www.nationalarchives.gov.uk/doc/open-government-licence/version/3/) | "Contains public sector information licensed under the Open Government Licence v3.0" |

The About screen (R2) needs these four notices. Because OpenStreetMap data is mixed into the city files, treat the files as an ODbL database unless the owner gets other advice.

## Not verified

- Nothing was checked on the ground. Opening hours, closures, restoration work and current operation are unknown.
- Entries sourced to OpenStreetMap rest on one community-edited element; pharmacies and clinics change often. Their `about` says only what the element shows. Street names are written without diacritics in places.
- Hospitals: emergency department, English-speaking staff and opening hours are not confirmed for any of them.
- Coordinates from Wikipedia can be coarse (Saigon Central Post Office, Hai Van Pass).
- No coordinates, because no clear match was found: Marble Mountains, Huyen Khong Cave, French Village, Landmark 81, Bui Vien, the coconut forest, the lantern boats, the Mekong Delta, the Ha Long places, and the places to stay, which are areas. Maps searches for them by their Vietnamese name where the data has one, else by the English name.
- Places to stay come from Wikivoyage listings that may be several years old.
- Emergency numbers are answered in Vietnamese only (GOV.UK).
- Ward and district names are left out: they changed in the 2025 reorganisation.
- Fewer than four entries: food areas and markets (all cities), HCMC medical, and places to stay (all cities).

## Candidate photos (not downloaded; for the owner to approve)

Wikimedia Commons, 30 files, 85 MB at original size; the app would ship resized WebP copies of a few MB in total. Author and licence are as the file page states them. Nobody has looked at the images, so check the subject, quality and any recognisable people before approving. CC BY and CC BY-SA need author, licence and link in `imageCredit`, and a note that the file was resized; an adapted CC BY-SA photo stays CC BY-SA.

No candidate yet: hanoi stays, da-nang worship, da-nang medical, hoi-an historical, hoi-an worship, hoi-an medical.

| City | Category | File page | Author | Licence | Size |
|---|---|---|---|---|---|
| hanoi | historical | https://commons.wikimedia.org/wiki/File:03801-Hanoi_%2832800622512%29.jpg | xiquinhosilva | CC BY 2.0 | 3000x2003, 2.2 MB |
| hanoi | worship | https://commons.wikimedia.org/wiki/File:Hanoi_sjc.jpg | Bonjin/凡人[ラナ] | CC BY-SA 2.0 | 2552x2848, 3.8 MB |
| hanoi | worship | https://commons.wikimedia.org/wiki/File:04329-Hanoi_%2832509095230%29.jpg | xiquinhosilva | CC BY 2.0 | 3000x2003, 2.0 MB |
| hanoi | markets | https://commons.wikimedia.org/wiki/File:Dong_Xuan_market.jpg | Juliana Ng from Singapore | CC BY 2.0 | 2272x1704, 1.8 MB |
| hanoi | markets | https://commons.wikimedia.org/wiki/File:Another_look_at_the_Dong_Xuan_Market_in_the_Hanoi_old_quarter_%2831454085665%29.jpg | shankar s. from Dubai, united arab emirates | CC BY 2.0 | 4000x3000, 4.9 MB |
| hanoi | markets | https://commons.wikimedia.org/wiki/File:Cho_Dong_Xuan_ban_dem.jpg | Buileducanh (thảo luận) | CC BY-SA 3.0 | 2592x1944, 0.6 MB |
| hanoi | medical | https://commons.wikimedia.org/wiki/File:B%E1%BB%87nh_vi%E1%BB%87n_B%E1%BA%A1ch_Mai-IMG_0458.jpg | Newone 08:29, 26 May 2011 (UTC) | CC BY-SA 3.0 | 2592x1936, 1.4 MB |
| hanoi | medical | https://commons.wikimedia.org/wiki/File:Gi%E1%BA%A3i_Ph%C3%B3ng_Road,_Hanoi_8208.jpg | Ltn12345 | CC BY-SA 4.0 | 4032x3024, 3.0 MB |
| hcmc | historical | https://commons.wikimedia.org/wiki/File:20180414_143744Dinh_%C4%90%E1%BB%99c_L%E1%BA%ADp_Nh%E1%BA%ADt_Qu%E1%BB%B3nh_Kim_Euncheol_Choi_Kwangmo_Saigon_Hotpot_City_Tour.jpg | choi kwangmo | CC0 | 5312x2988, 5.4 MB |
| hcmc | worship | https://commons.wikimedia.org/wiki/File:2023-12-10_Notre-Dame_Cathedral_Basilica_of_Saigon_%28Nh%C3%A0_th%E1%BB%9D_ch%C3%ADnh_t%C3%B2a_%C4%90%E1%BB%A9c_B%C3%A0_S%C3%A0i_G%C3%B2n%29_01.jpg | 源義信 | CC BY-SA 4.0 | 4096x3072, 3.5 MB |
| hcmc | markets | https://commons.wikimedia.org/wiki/File:Binh_Tay_Market_%2831382551786%29.jpg | Ondrej Pospisil | CC BY-SA 2.0 | 3082x2245, 2.0 MB |
| hcmc | markets | https://commons.wikimedia.org/wiki/File:Binh_Tay_market_10.jpg | Syced | CC0 | 4080x3072, 3.7 MB |
| hcmc | markets | https://commons.wikimedia.org/wiki/File:Binh_Tay_market_11.jpg | Syced | CC0 | 3072x4080, 2.4 MB |
| hcmc | medical | https://commons.wikimedia.org/wiki/File:Benh_vien_Cho_Ray_-ph%C6%B0%E1%BB%9Dng_12,_Qu%E1%BA%ADn_5,_TPHCM,_Vi%E1%BB%87t_Nam_-_panoramio.jpg | trungydang | CC BY 3.0 | 3264x2448, 3.3 MB |
| hcmc | medical | https://commons.wikimedia.org/wiki/File:Benh_vien_cho_ray,phuong_7,_Qu%E1%BA%ADn_11,_TPHCM,_Vi%E1%BB%87t_Nam_-_panoramio.jpg | trungydang | CC BY 3.0 | 2816x1880, 1.5 MB |
| hcmc | medical | https://commons.wikimedia.org/wiki/File:B%E1%BB%87nh_Vi%E1%BB%87n_Ch%E1%BB%A3_R%E1%BA%A9y-ph%C6%B0%E1%BB%9Dng_12,_Qu%E1%BA%ADn_5,_TPHCM,_Vi%E1%BB%87t_Nam_-_panoramio.jpg | trungydang | CC BY 3.0 | 3264x2448, 3.0 MB |
| hcmc | stays | https://commons.wikimedia.org/wiki/File:20180413-18vantage_view_from_Prague_Hotel,_Th%C3%A0nh_ph%E1%BB%91_H%E1%BB%93_Ch%C3%AD_Minh.jpg | choi kwangmo | CC0 | 1599x899, 0.2 MB |
| da-nang | historical | https://commons.wikimedia.org/wiki/File:Le_mus%C3%A9e_Cham_%28Da_Nang%29_%284395751687%29.jpg | Jean-Pierre Dalbéra from Paris, France | CC BY 2.0 | 2400x2400, 1.4 MB |
| da-nang | markets | https://commons.wikimedia.org/wiki/File:Con_Market_across_intersection.JPG | Dragfyre | CC BY-SA 3.0 | 2048x1536, 1.3 MB |
| da-nang | markets | https://commons.wikimedia.org/wiki/File:Cho_Han_Da_Nang.JPG | Dragfyre | CC BY-SA 3.0 | 2048x1536, 1.3 MB |
| da-nang | markets | https://commons.wikimedia.org/wiki/File:Cho_Han_Entrance.JPG | Dragfyre | CC BY-SA 3.0 | 2048x1536, 1.6 MB |
| da-nang | stays | https://commons.wikimedia.org/wiki/File:Bai_bien_My_Khe.jpg | Viethavvh at Vietnamese Wikipedia | Public domain | 2048x1536, 0.7 MB |
| da-nang | stays | https://commons.wikimedia.org/wiki/File:Beach_of_Da_Nang,_inner-gulf.jpg | Fa2f | CC BY 3.0 | 2816x1095, 0.5 MB |
| da-nang | stays | https://commons.wikimedia.org/wiki/File:Boats_on_My_Khe_Beach_1.jpg | Christophe95 | CC BY-SA 4.0 | 5184x3888, 8.6 MB |
| hoi-an | markets | https://commons.wikimedia.org/wiki/File:Ch%E1%BB%A3_H%E1%BB%99i_An_-_Hoi_An_Market_%282024%29_-_img_01.jpg | Chainwit. | CC BY 4.0 | 4032x3024, 2.9 MB |
| hoi-an | markets | https://commons.wikimedia.org/wiki/File:Ch%E1%BB%A3_H%E1%BB%99i_An_-_Hoi_An_Market_%282024%29_-_img_02.jpg | Chainwit. | CC BY 4.0 | 3981x2984, 2.8 MB |
| hoi-an | markets | https://commons.wikimedia.org/wiki/File:Ch%E1%BB%A3_H%E1%BB%99i_An,_Qu%E1%BA%A3ng_Nam.jpeg | Linhcandng (thảo luận) | CC BY-SA 3.0 | 3088x1744, 1.3 MB |
| hoi-an | stays | https://commons.wikimedia.org/wiki/File:2024-11-23_A_street_in_Hoi_An_1.jpg | Alexkom000 | CC BY 4.0 | 4832x3221, 6.5 MB |
| hoi-an | stays | https://commons.wikimedia.org/wiki/File:2024-11-23_A_street_in_Hoi_An_2.jpg | Alexkom000 | CC BY 4.0 | 4001x2667, 4.5 MB |
| hoi-an | stays | https://commons.wikimedia.org/wiki/File:2024-11-23_A_street_in_Hoi_An_3.jpg | Alexkom000 | CC BY 4.0 | 5188x3459, 7.0 MB |

## Trip content for Ho Chi Minh City, Da Nang and Hoi An

Checked 2026-12-25 with web search summaries (facts carried over from `vietnam-practical.md` keep its 2026-12-23). Each entry names its source in the city file. Weak points:

- Mostly travel blogs, tour sellers and tourism sites; pages were read as search summaries, not opened. Prices and hours often disagree between sources.
- Where a source gives only the place or the fact, shot light, framing and filming rules are our own suggestions.
- No filming rule was found for most places. Other Da Nang beaches (Phuoc My, Man Thai, Son Tra) have no flag or lifeguard information; the tip says so. Checked again 2026-12-30 for Con market, Phung Hung house and the other beaches.
- Food is listed by city, not tied to a stop.
