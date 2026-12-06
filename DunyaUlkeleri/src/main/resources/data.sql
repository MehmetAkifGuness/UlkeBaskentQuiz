-- NOTE: Postgres'ta eski surumlerden kalan DB'lerde `users.custom_avatar` bazen OID (large object) olabilir.
-- Spring Boot `data.sql` calistirirken ScriptUtils icerdeki `;` karakterlerine gore parcala yapar.
-- Bu nedenle `DO $$ ... $$` gibi PL/pgSQL bloklari burada guvenli degil (startup'ta Unterminated dollar quote hatasi verir).
-- OID -> bytea donusumu, uygulama baslangicinda Java tarafinda otomatik yapilir (bkz: config/PostgresCustomAvatarMigration.java).

-- A
INSERT INTO question (country_name, capital_name, continent) VALUES ('Afganistan', 'Kabil', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Almanya', 'Berlin', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Amerika Birleşik Devletleri', 'Washington, D.C.', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Andorra', 'Andorra la Vella', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Angola', 'Luanda', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Antigua ve Barbuda', 'St. John''s', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Arjantin', 'Buenos Aires', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Arnavutluk', 'Tiran', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Avustralya', 'Canberra', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Avusturya', 'Viyana', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Azerbaycan', 'Bakü', 'Asya') ON CONFLICT (country_name) DO NOTHING;

-- B
INSERT INTO question (country_name, capital_name, continent) VALUES ('Bahamalar', 'Nassau', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Bahreyn', 'Manama', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Bangladeş', 'Dakka', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Barbados', 'Bridgetown', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Belçika', 'Brüksel', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Belize', 'Belmopan', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Benin', 'Porto-Novo', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Belarus (Beyaz Rusya)', 'Minsk', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Bhutan', 'Thimphu', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Birleşik Arap Emirlikleri', 'Abu Dabi', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Birleşik Krallık', 'Londra', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Bolivya', 'Sucre', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Bosna-Hersek', 'Saraybosna', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Botsvana', 'Gaborone', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Brezilya', 'Brasília', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Brunei', 'Bandar Seri Begawan', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Bulgaristan', 'Sofya', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Burkina Faso', 'Ouagadougou', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Burundi', 'Gitega', 'Afrika') ON CONFLICT (country_name) DO NOTHING;

-- C - Ç
INSERT INTO question (country_name, capital_name, continent) VALUES ('Cezayir', 'Cezayir', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Cibuti', 'Cibuti', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Çad', 'Encemine', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Çekya', 'Prag', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Çin', 'Pekin', 'Asya') ON CONFLICT (country_name) DO NOTHING;

-- D
INSERT INTO question (country_name, capital_name, continent) VALUES ('Danimarka', 'Kopenhag', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Doğu Timor', 'Dili', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Dominik Cumhuriyeti', 'Santo Domingo', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Dominika', 'Roseau', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;

-- E
INSERT INTO question (country_name, capital_name, continent) VALUES ('Ekvador', 'Kito', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Ekvator Ginesi', 'Malabo', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('El Salvador', 'San Salvador', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Endonezya', 'Cakarta', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Eritre', 'Asmara', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Ermenistan', 'Erivan', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Estonya', 'Tallinn', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Esvatini', 'Mbabane', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Etiyopya', 'Addis Ababa', 'Afrika') ON CONFLICT (country_name) DO NOTHING;

-- F
INSERT INTO question (country_name, capital_name, continent) VALUES ('Fas', 'Rabat', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Fiji', 'Suva', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Fildişi Sahili', 'Yamoussoukro', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Filipinler', 'Manila', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Filistin', 'Doğu Kudüs / Ramallah', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Finlandiya', 'Helsinki', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Fransa', 'Paris', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;

-- G
INSERT INTO question (country_name, capital_name, continent) VALUES ('Gabon', 'Libreville', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Gambiya', 'Banjul', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Gana', 'Akra', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Gine', 'Konakri', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Gine-Bissau', 'Bissau', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Grenada', 'St. George''s', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Guatemala', 'Guatemala', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Guyana', 'Georgetown', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Güney Afrika', 'Pretoria', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Güney Kore', 'Seul', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Güney Sudan', 'Juba', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Gürcistan', 'Tiflis', 'Asya') ON CONFLICT (country_name) DO NOTHING;

-- H
INSERT INTO question (country_name, capital_name, continent) VALUES ('Haiti', 'Port-au-Prince', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Hırvatistan', 'Zagreb', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Hindistan', 'Yeni Delhi', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Hollanda', 'Amsterdam', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Honduras', 'Tegucigalpa', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;

-- I - İ
INSERT INTO question (country_name, capital_name, continent) VALUES ('Irak', 'Bağdat', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('İran', 'Tahran', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('İrlanda', 'Dublin', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('İspanya', 'Madrid', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('İsrail', 'Tel Aviv', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('İsveç', 'Stokholm', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('İsviçre', 'Bern', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('İtalya', 'Roma', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('İzlanda', 'Reykjavik', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;

-- J
INSERT INTO question (country_name, capital_name, continent) VALUES ('Jamaika', 'Kingston', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Japonya', 'Tokyo', 'Asya') ON CONFLICT (country_name) DO NOTHING;

-- K
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kamboçya', 'Phnom Penh', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kamerun', 'Yaoundé', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kanada', 'Ottawa', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Karadağ', 'Podgorica', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Katar', 'Doha', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kazakistan', 'Astana', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kenya', 'Nairobi', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kıbrıs Cumhuriyeti', 'Lefkoşa', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kırgızistan', 'Bişkek', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kiribati', 'Tarawa', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kolombiya', 'Bogotá', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Komorlar', 'Moroni', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kongo Cumhuriyeti', 'Brazzaville', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kongo Demokratik Cumhuriyeti', 'Kinşasa', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kosta Rika', 'San José', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kuveyt', 'Kuveyt', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kuzey Kore', 'Pyongyang', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Kuzey Makedonya', 'Üsküp', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Küba', 'Havana', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;

-- L
INSERT INTO question (country_name, capital_name, continent) VALUES ('Laos', 'Vientiane', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Lesotho', 'Maseru', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Letonya', 'Riga', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Liberya', 'Monrovia', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Libya', 'Trablus', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Liechtenstein', 'Vaduz', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Litvanya', 'Vilnius', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Lübnan', 'Beyrut', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Lüksemburg', 'Lüksemburg', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;

-- M
INSERT INTO question (country_name, capital_name, continent) VALUES ('Macaristan', 'Budapeşte', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Madagaskar', 'Antananarivo', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Malavi', 'Lilongwe', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Maldivler', 'Malé', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Malezya', 'Kuala Lumpur', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Mali', 'Bamako', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Malta', 'Valletta', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Marshall Adaları', 'Majuro', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Mauritius', 'Port Louis', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Meksika', 'Meksiko', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Mısır', 'Kahire', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Mikronezya', 'Palikir', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Moğolistan', 'Ulan Batur', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Moldova', 'Kişinev', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Monako', 'Monako', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Moritanya', 'Nuakşot', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Mozambik', 'Maputo', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Myanmar', 'Naypyidaw', 'Asya') ON CONFLICT (country_name) DO NOTHING;

-- N
INSERT INTO question (country_name, capital_name, continent) VALUES ('Namibya', 'Windhoek', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Nauru', 'Yaren', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Nepal', 'Katmandu', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Nikaragua', 'Managua', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Nijer', 'Niamey', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Nijerya', 'Abuja', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Norveç', 'Oslo', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;

-- O - Ö
INSERT INTO question (country_name, capital_name, continent) VALUES ('Orta Afrika Cumhuriyeti', 'Bangui', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Özbekistan', 'Taşkent', 'Asya') ON CONFLICT (country_name) DO NOTHING;

-- P
INSERT INTO question (country_name, capital_name, continent) VALUES ('Pakistan', 'İslamabad', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Palau', 'Ngerulmud', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Panama', 'Panama', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Papua Yeni Gine', 'Port Moresby', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Paraguay', 'Asunción', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Peru', 'Lima', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Polonya', 'Varşova', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Portekiz', 'Lizbon', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;

-- R
INSERT INTO question (country_name, capital_name, continent) VALUES ('Romanya', 'Bükreş', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Ruanda', 'Kigali', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Rusya', 'Moskova', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;

-- S - Ş
INSERT INTO question (country_name, capital_name, continent) VALUES ('Saint Kitts ve Nevis', 'Basseterre', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Saint Lucia', 'Castries', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Saint Vincent ve Grenadinler', 'Kingstown', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Samoa', 'Apia', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('San Marino', 'San Marino', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Sao Tome ve Principe', 'São Tomé', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Senegal', 'Dakar', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Seyşeller', 'Victoria', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Sırbistan', 'Belgrad', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Sierra Leone', 'Freetown', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Singapur', 'Singapur', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Slovakya', 'Bratislava', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Slovenya', 'Ljubljana', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Solomon Adaları', 'Honiara', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Somali', 'Mogadişu', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Sri Lanka', 'Sri Jayawardenepura Kotte', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Sudan', 'Hartum', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Surinam', 'Paramaribo', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Suriye', 'Şam', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Suudi Arabistan', 'Riyad', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Şili', 'Santiago', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;

-- T
INSERT INTO question (country_name, capital_name, continent) VALUES ('Tacikistan', 'Duşanbe', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Tanzanya', 'Dodoma', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Tayland', 'Bangkok', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Togo', 'Lomé', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Tonga', 'Nukuʻalofa', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Trinidad ve Tobago', 'Port of Spain', 'Kuzey Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Tunus', 'Tunus', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Tuvalu', 'Funafuti', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Türkiye', 'Ankara', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Türkmenistan', 'Aşkabat', 'Asya') ON CONFLICT (country_name) DO NOTHING;

-- U - Ü
INSERT INTO question (country_name, capital_name, continent) VALUES ('Uganda', 'Kampala', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Ukrayna', 'Kiev', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Umman', 'Maskat', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Uruguay', 'Montevideo', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Ürdün', 'Amman', 'Asya') ON CONFLICT (country_name) DO NOTHING;

-- V
INSERT INTO question (country_name, capital_name, continent) VALUES ('Vanuatu', 'Port Vila', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Vatikan', 'Vatikan', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Venezuela', 'Karakas', 'Güney Amerika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Vietnam', 'Hanoi', 'Asya') ON CONFLICT (country_name) DO NOTHING;

-- Y
INSERT INTO question (country_name, capital_name, continent) VALUES ('Yemen', 'San''a', 'Asya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Yeni Zelanda', 'Wellington', 'Okyanusya') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Yeşil Burun Adaları', 'Praia', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Yunanistan', 'Atina', 'Avrupa') ON CONFLICT (country_name) DO NOTHING;

-- Z
INSERT INTO question (country_name, capital_name, continent) VALUES ('Zambiya', 'Lusaka', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
INSERT INTO question (country_name, capital_name, continent) VALUES ('Zimbabve', 'Harare', 'Afrika') ON CONFLICT (country_name) DO NOTHING;
