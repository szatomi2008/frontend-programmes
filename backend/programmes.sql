DROP DATABASE IF EXISTS programmes;
CREATE DATABASE programmes CHARACTER SET utf8mb4 COLLATE utf8mb4_hungarian_ci;
USE programmes;

CREATE TABLE parties (
    id INT(11) NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    full_name VARCHAR(500) NOT NULL,
    founded_year INT(11) NOT NULL,
    description TEXT,
    image VARCHAR(255) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY name (name)
);

CREATE TABLE programmes (
    id INT(11) NOT NULL AUTO_INCREMENT,
    party_id INT(11) NOT NULL,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    year INT(11) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY party_id (party_id),
    CONSTRAINT programmes_ibfk_1 FOREIGN KEY (party_id) REFERENCES parties (id) ON DELETE CASCADE
);

CREATE TABLE promises (
    id INT(11) NOT NULL AUTO_INCREMENT,
    programme_id INT(11) NOT NULL,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    category VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY programme_id (programme_id),
    CONSTRAINT promises_ibfk_1 FOREIGN KEY (programme_id) REFERENCES programmes (id) ON DELETE CASCADE
);

INSERT INTO parties (id, name, full_name, founded_year, description, image) VALUES
    (1, 'Fidesz', 'Fidesz-Magyar Polgári Szövetség', 1988, 'Jobboldali, nemzeti konzervatív párt', '/images/fidesz.svg'),
    (2, 'MSZP', 'Magyar Szocialista Párt', 1989, 'Baloldali, szociáldemokrata párt', NULL),
    (3, 'DK', 'Demokratikus Koalíció', 2011, 'Centripetális, liberális párt', '/images/dk.jpg'),
    (4, 'TISZA', 'Tisztelet és Szabadság Párt', 2020, 'Középutas, az európai integrációt támogató párt', '/images/Tisza.svg'),
    (5, 'Mi Hazánk', 'Mi Hazánk Mozgalom', 2018, 'Nemzeti radikális párt', '/images/mi-hazank.jpg'),
    (6, 'MKKP', 'Magyar Kétfarkú Kutya Párt', 2006, 'Szatirikus párt', '/images/mkkp.png');

INSERT INTO programmes (id, party_id, title, description, year) VALUES
    (1, 1, 'nincs programja', 'A párt nem készített választási programot', NULL),
    (2, 2, 'Szociális Magyarország', 'Bérek, egészségügy és oktatás fejlesztése', 2022),
    (3, 3, 'Dobrev Klára vállalásai', 'Jogállamiság helyreállítása és korrupció elleni harc', 2022),
    (4, 4, 'A működő és emberséges Magyarország alapjai', 'Korrupció elleni harc, jogállamiság és gazdasági reformok', 2023),
    (5, 5, 'Virradat program', 'A bevándorlás megállítása és a hazai gazdaság védelme', 2022),
    (6, 6, 'MKKP program', 'Szatirikus kritika a politikai helyzetről', 2022);

INSERT INTO promises (id, programme_id, title, description, category) VALUES
    (1, 1, 'Széchenyi Plusz Program', 'Oligarchák feltőkésítése közpénzből', 'Gazdaság'),
    (2, 1, 'Családvédelmi akcióterv', 'Családok létminimum alatt tartása', 'Család'),
    (3, 1, 'Infláció', 'Forint gyengítése', 'Munkaerőpiac'),
    (4, 1, 'Akkumulátor gyárak', 'Mérgezés; migráció; alacsony bérek támogatása', 'Közszolgáltatások'),
    (7, 2, 'Bérrendezés', 'Minden munkavállalónak méltó; megélhetési szintű bér biztosítása', 'Munkaerőpiac'),
    (8, 2, 'Egészségügyi Forrásoknak Prioritás', 'Egészségügy finanszírozásának jelentős növelése és kapacitásbővítés', 'Egészségügy'),
    (9, 2, 'Oktatás Fejlesztése', 'Tanárbérek emelése és oktatási infrastruktúra korszerűsítése', 'Oktatás'),
    (10, 2, 'Szociális Segítségnyújtás Erősítése', 'Munkanélküli segély és szociális ellátások bővítése', 'Szociális'),
    (13, 3, 'Jogállamiság Helyreállítása', 'Független bíróságok; szabad sajtó és véleményszabadság védelme', 'Jogállamiság'),
    (14, 3, 'Korrupció Elleni Harc', 'Transzparencia és elszámoltathatóság előírása a közintézményi szféra számára', 'Korrupció'),
    (15, 3, 'EU Forrásokhoz Való Hozzáférés', 'Az előítélkezési eljárások feloldása és EU-s támogatások visszanyerése', 'EU-integráció'),
    (16, 3, 'Liberális Családpolitika', 'Azonos nemű párok és LGBTQ+ jogai védelme', 'Szociális'),
    (19, 4, 'Zéró tolerancia a korrupcióval', 'Független eljárások a közpénz eltékozlása ellen', 'Korrupció'),
    (20, 4, 'Gazdasági racionalizálás', 'EU pénzek hazahozatala és a nemzetre fordítása', 'Gazdaság'),
    (21, 4, 'Európai integráció megerősítése', 'EU konvenciók betartása és szolidaritás az uniós értékekkel', 'EU-integráció'),
    (22, 4, 'Oktatási függetlenség', 'Az oktatás politikai befolyástól való függetlenítése', 'Oktatás'),
    (25, 5, 'Bevándorlás megállítása', 'Szigorúbb bevándorlási szabályozás és illegális migráció elleni intézkedések', 'Migráció'),
    (26, 5, 'Multikultúra ellen', 'A magyar nemzeti identitás és kultúra védelme és hangsúlyozása', 'Kultúra'),
    (27, 5, 'Nemzetgazdaság védelme', 'Hazai termelés és vállalkozások ösztönzése külföldi verseny ellen', 'Gazdaság'),
    (28, 5, 'Egyházak védelme', 'Keresztény értékek és erkölcsök nyilvános támogatása', 'Vallás'),
    (31, 6, 'Abszurd politikára válasz', 'Szatírikus megközelítésű kritika a jelenlegi politikai helyzetről', 'Szatíra'),
    (32, 6, 'Közérdekű kritika', 'Érdekes és humoros módon felhívni a figyelmet fontos társadalmi problémákra', 'Közérdek'),
    (33, 6, 'Vallásszabadság és szekularizáció', 'A vallásszabadság mellett a vallás és állam szétválasztása', 'Vallás'),
    (34, 6, 'LGBTQ+ jogok támogatása', 'Az azonos nemű párok házassági joga és mindennemű LGBTQ+ jogok védelme', 'Szociális');
