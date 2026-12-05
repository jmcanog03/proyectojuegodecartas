-- CRIATURAS DE FUEGO
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('F01','Dragon Igneo','FUEGO',9,8,'/img/criaturas/dragon-igneo.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('F02','Fenix Carmesi','FUEGO',9,5,'/img/criaturas/fenix-carmesi.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('F03','Salamandra Ambar','FUEGO',8,3,'/img/criaturas/salamandra-ambar.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('F04','Golem de Magma','FUEGO',5,8,'/img/criaturas/golem-de-magma.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('F05','Zorro Solar','FUEGO',6,5,'/img/criaturas/zorro-solar.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('F06','Chispa Errante','FUEGO',4,4,'/img/criaturas/chispa-errante.webp');

-- CRIATURAS DE AGUA
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('A01','Leviatan Azul','AGUA',9,7,'/img/criaturas/leviatan-azul.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('A02','Sirena de Coral','AGUA',8,4,'/img/criaturas/sirena-de-coral.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('A03','Tortuga Abisal','AGUA',3,10,'/img/criaturas/tortuga-abisal.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('A04','Centinela de Mareas','AGUA',5,8,'/img/criaturas/centinela-de-mareas.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('A05','Naiade de Bruma','AGUA',6,5,'/img/criaturas/naiade-de-bruma.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('A06','Pez Linterna','AGUA',4,4,'/img/criaturas/pez-linterna.webp');

-- CRIATURAS DE PLANTA
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('P01','Ent Ancestral','PLANTA',4,10,'/img/criaturas/ent-ancestral.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('P02','Lobo de Musgo','PLANTA',9,4,'/img/criaturas/lobo-de-musgo.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('P03','Espinazo Verde','PLANTA',8,4,'/img/criaturas/espinazo-verde.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('P04','Guardian de Raices','PLANTA',5,9,'/img/criaturas/guardian-de-raices.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('P05','Driada del Alba','PLANTA',6,5,'/img/criaturas/driada-del-alba.webp');
INSERT IGNORE INTO criatura (codigo,nombre,elemento,ataque,defensa,imagen) VALUES ('P06','Brote Saltarin','PLANTA',3,5,'/img/criaturas/brote-saltarin.webp');

-- MAZOS PREDEFINIDOS
INSERT IGNORE INTO mazo(codigo,nombre,predefinido) VALUES ('FURIA','Furia Elemental',true),('GUARDIANES','Guardianes del Nexus',true),('EQUILIBRIO','Equilibrio Primordial',true);

-- ASOCIACIONES DEL MAZO FURIA
INSERT IGNORE INTO mazo_criatura (mazo_id, criatura_id) SELECT m.id, c.id FROM mazo m JOIN criatura c ON c.codigo IN ('F01','F03','F05','A02','A05','P02','P03','P05') WHERE m.codigo = 'FURIA';

-- ASOCIACIONES DEL MAZO GUARDIANES
INSERT IGNORE INTO mazo_criatura (mazo_id, criatura_id) SELECT m.id, c.id FROM mazo m JOIN criatura c ON c.codigo IN ('F04','F05','A03','A04','A05','P01','P04','P05') WHERE m.codigo = 'GUARDIANES';

-- ASOCIACIONES DEL MAZO EQUILIBRIO
INSERT IGNORE INTO mazo_criatura (mazo_id, criatura_id) SELECT m.id, c.id FROM mazo m JOIN criatura c ON c.codigo IN ('F02','F04','F05','A02','A03','P03','P04','P05') WHERE m.codigo = 'EQUILIBRIO';