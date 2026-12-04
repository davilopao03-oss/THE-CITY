DROP DATABASE IF EXISTS THECITY;
CREATE DATABASE THECITY;
USE THECITY;

 CREATE TABLE Area (
  IdArea int NOT NULL AUTO_INCREMENT,
  AreaNome varchar(100) NOT NULL,
  PRIMARY KEY (IdArea) 
);

CREATE TABLE Efeito (
  idEfeito int NOT NULL AUTO_INCREMENT,
  nomeInterno varchar(100) NOT NULL,
  descricao text NOT NULL,
  valorBase int NOT NULL,
  PRIMARY KEY (idEfeito)
);

CREATE TABLE Equipamento (
  idEquipamento INT NOT NULL AUTO_INCREMENT,
  nome varchar(100) NOT NULL,
  descricao text NOT NULL,
  efeitoEquipamento text NOT NULL,
  PRIMARY KEY (idEquipamento) 
);

CREATE TABLE Fita (
  idFita int NOT NULL,
  nomeFita varchar(100) NOT NULL,
  descricao text NOT NULL,
  efeitoFita text NOT NULL,
  PRIMARY KEY (idFita)
);

CREATE TABLE Passiva (
  idPassiva int NOT NULL auto_increment,
  nomeInterno varchar(100) NOT NULL,
  descricao text NOT NULL,
  PRIMARY KEY (idPassiva)
);

CREATE TABLE Inimigo (
  idInimigo int NOT NULL auto_increment,
  nome VARCHAR(100) NOT NULL,
  hpMax int NOT NULL,
  LuzMax int NOT NULL,
  Postura int NOT NULL,
  PRIMARY KEY (idInimigo)
);

CREATE TABLE ResistenciaInimigo (
  InimigoIdInimigo INT NOT NULL,
  tipoDano ENUM('CORTE', 'PERFURACAO', 'CONTUSAO') NOT NULL,
  multHp FLOAT NOT NULL DEFAULT 1.0,
  multStagger FLOAT NOT NULL DEFAULT 1.0,
  PRIMARY KEY (InimigoIdInimigo, tipoDano),
  CONSTRAINT fk_ResistenciaInimigo_Inimigo FOREIGN KEY (InimigoIdInimigo)
    REFERENCES Inimigo (idInimigo) ON DELETE CASCADE
);

CREATE TABLE Livros (
  idLivro int NOT NULL auto_increment,
  nome varchar(100) NOT NULL,
  descricao varchar(500) NOT NULL,
  PRIMARY KEY (idLivro)
);

CREATE TABLE PaginasCombate (
  idPagina INT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(100) NOT NULL,
  custo_luz INT NOT NULL,
  Descricao TEXT NOT NULL,
  caminhoImagem VARCHAR(150) NULL,
  inicial TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (idPagina)
);

CREATE TABLE DadoPagina (
  idDado INT NOT NULL AUTO_INCREMENT,
  PaginasCombateIdPagina INT NOT NULL,
  ordem INT NOT NULL,
  valorMin INT NOT NULL,
  valorMax INT NOT NULL,
  tipoDano ENUM('CORTE', 'PERFURACAO', 'CONTUSAO', 'BLOQUEIO', 'ESQUIVA') NOT NULL,
  PRIMARY KEY (idDado),
  KEY fk_DadoPagina_Pagina_idx (PaginasCombateIdPagina),
  CONSTRAINT fk_DadoPagina_Pagina FOREIGN KEY (PaginasCombateIdPagina) REFERENCES PaginasCombate (idPagina)
);

CREATE TABLE Npc (
  idNPC int NOT NULL auto_increment,
  nome varchar(50) NOT NULL,
  AreaIdArea int DEFAULT NULL,
  PRIMARY KEY (idNPC),
  KEY fk_NPC_Area1_idx (AreaIdArea),
  CONSTRAINT fk_NPC_Area1 FOREIGN KEY (AreaIdArea) REFERENCES Area (IdArea)
);

CREATE TABLE Objeto (
  idObjeto int NOT NULL auto_increment,
  nome varchar(100) NOT NULL,
  interativo tinyint NOT NULL,
  AreaIdArea int NOT NULL,
  PRIMARY KEY (idObjeto),
  KEY fk_Objeto_Area1_idx (AreaIdArea),
  CONSTRAINT fk_Objeto_Area1 FOREIGN KEY (AreaIdArea) REFERENCES Area (IdArea)
);

CREATE TABLE Danton (
  idDanton int NOT NULL,
  hpMax int NOT NULL,
  LuzMax int NOT NULL,
  RankingFixer varchar(1) NOT NULL,
  PosicaoX int NOT NULL,
  PosicaoY int NOT NULL,
  PosturaMax int NOT NULL,
  FitaIdFita int DEFAULT NULL,
  AreaIdArea int NOT NULL,
  PRIMARY KEY (idDanton),
  KEY fk_Danton_Fita1_idx (FitaIdFita),
  KEY fk_Danton_Area1_idx (AreaIdArea),
  CONSTRAINT fk_Danton_Area1 FOREIGN KEY (AreaIdArea) REFERENCES Area (IdArea),
  CONSTRAINT fk_Danton_Fita1 FOREIGN KEY (FitaIdFita) REFERENCES Fita (idFita)
);

CREATE TABLE Dialogo (
  idDialogo int NOT NULL AUTO_INCREMENT,
  texto text NOT NULL,
  NPCIdNPC int NULL,
  PRIMARY KEY (idDialogo),
  KEY fk_Dialogo_NPC1_idx (NPCIdNPC),
  CONSTRAINT fk_Dialogo_NPC1 FOREIGN KEY (NPCIdNPC) REFERENCES Npc (idNPC)
);

CREATE TABLE Combate (
  idCombate int NOT NULL AUTO_INCREMENT,
  resultado tinyint NOT NULL,
  DialogoIdDialogo int NOT NULL,
  PRIMARY KEY (idCombate),
  KEY fk_Combate_Dialogo1_idx (DialogoIdDialogo),
  CONSTRAINT fk_Combate_Dialogo1 FOREIGN KEY (DialogoIdDialogo) REFERENCES Dialogo (idDialogo)
);

CREATE TABLE SaveGame (
  idSave int NOT NULL AUTO_INCREMENT,
  dataSave timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  idAreaAtual int NOT NULL,
  posicaoX int NOT NULL,
  posicaoY int NOT NULL,
  hpMaxAtual int NOT NULL,
  luzMaxAtual int NOT NULL,
  PosturaMaxAtual int NOT NULL,
  FixerGradeAtual varchar(1) NOT NULL,
  AreaIdArea int NOT NULL,
  LivrosIdLivro INT NULL,
  PRIMARY KEY (idSave),
  KEY fk_Save_game_Area1_idx (AreaIdArea),
  KEY fk_Save_game_Livros1_idx (LivrosIdLivro),
  CONSTRAINT fk_Save_game_Area1 FOREIGN KEY (AreaIdArea) REFERENCES Area (IdArea),
  CONSTRAINT fk_Save_game_Livros1 FOREIGN KEY (LivrosIdLivro) REFERENCES Livros (idLivro)
);

CREATE TABLE ParticipanteCombate (
  idParticipante INT NOT NULL AUTO_INCREMENT,
  CombateIdCombate INT NOT NULL,
  idEntidade INT NOT NULL,
  tipoEntidade VARCHAR(20) NOT NULL,
  nome VARCHAR(60) NOT NULL,
  hpAtual INT NOT NULL,
  hpMax INT NOT NULL,
  posturaAtual INT NOT NULL,
  posturaMax INT NOT NULL,
  luzAtual INT NOT NULL,
  luzMax INT NOT NULL,
  moedasEmocao INT NOT NULL DEFAULT 0,
  nivelEmocaoAtual INT NOT NULL DEFAULT 0,
  staggered BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (idParticipante),
  KEY fk_ParticipanteCombate_Combate_idx (CombateIdCombate),
  CONSTRAINT fk_ParticipanteCombate_Combate FOREIGN KEY (CombateIdCombate) REFERENCES Combate (idCombate)
);

CREATE TABLE CartaCombate (
  idCarta INT NOT NULL AUTO_INCREMENT,
  ParticipanteCombateIdParticipante INT NOT NULL,
  PaginasCombateIdPagina INT NOT NULL,
  zona ENUM('COMPRA', 'MAO', 'DESCARTE') NOT NULL DEFAULT 'COMPRA',
  posicao INT NOT NULL DEFAULT 0,
  PRIMARY KEY (idCarta),
  KEY fk_CartaCombate_Participante_idx (ParticipanteCombateIdParticipante),
  KEY fk_CartaCombate_Pagina_idx (PaginasCombateIdPagina),
  CONSTRAINT fk_CartaCombate_Participante FOREIGN KEY (ParticipanteCombateIdParticipante)
    REFERENCES ParticipanteCombate (idParticipante) ON DELETE CASCADE,
  CONSTRAINT fk_CartaCombate_Pagina FOREIGN KEY (PaginasCombateIdPagina)
    REFERENCES PaginasCombate (idPagina)
);

CREATE TABLE HistoricoCombate (
  idHistorico INT NOT NULL AUTO_INCREMENT,
  numeroTurno INT NOT NULL,
  CombateIdCombate INT NOT NULL,
  idAtacante INT NOT NULL,
  idDefensor INT NOT NULL,
  idVencedor INT NULL,
  PaginasCombateIdPagina INT NOT NULL,
  dadoOrdem INT NOT NULL,
  valorRoladoAtacante INT NOT NULL,
  valorRoladoDefensor INT NOT NULL,
  tipoDano ENUM('CORTE', 'PERFURACAO', 'CONTUSAO', 'BLOQUEIO', 'ESQUIVA') NOT NULL,
  danoCausado INT NOT NULL DEFAULT 0,
  danoPosturaCausado INT NOT NULL DEFAULT 0,
  efeitoAplicado VARCHAR(120) NULL,
  PRIMARY KEY (idHistorico),
  KEY fk_Historico_Combate_idx (CombateIdCombate),
  KEY fk_Historico_Pagina_idx (PaginasCombateIdPagina),
  KEY fk_Historico_Atacante_idx (idAtacante),
  KEY fk_Historico_Defensor_idx (idDefensor),
  KEY fk_Historico_Vencedor_idx (idVencedor),
  CONSTRAINT fk_Historico_Combate FOREIGN KEY (CombateIdCombate) REFERENCES Combate (idCombate),
  CONSTRAINT fk_Historico_Pagina FOREIGN KEY (PaginasCombateIdPagina) REFERENCES PaginasCombate (idPagina),
  CONSTRAINT fk_Historico_Atacante FOREIGN KEY (idAtacante) REFERENCES ParticipanteCombate (idParticipante),
  CONSTRAINT fk_Historico_Defensor FOREIGN KEY (idDefensor) REFERENCES ParticipanteCombate (idParticipante),
  CONSTRAINT fk_Historico_Vencedor FOREIGN KEY (idVencedor) REFERENCES ParticipanteCombate (idParticipante)
);

CREATE TABLE DadosVelocidade (
  idSlot INT NOT NULL AUTO_INCREMENT,
  CombateIdCombate INT NOT NULL,
  ParticipanteCombateIdParticipante INT NOT NULL,
  SlotIndice INT NOT NULL,
  ValorRolado INT NOT NULL,
  PaginasCombateIdPagina INT NULL,
  SlotAlvoIdSlot INT NULL,
  PRIMARY KEY (idSlot),
  KEY fk_DadosVelocidade_Combate_idx (CombateIdCombate),
  KEY fk_DadosVelocidade_Participante_idx (ParticipanteCombateIdParticipante),
  KEY fk_DadosVelocidade_Pagina_idx (PaginasCombateIdPagina),
  KEY fk_DadosVelocidade_SlotAlvo_idx (SlotAlvoIdSlot),
  CONSTRAINT fk_DadosVelocidade_Combate FOREIGN KEY (CombateIdCombate) REFERENCES Combate (idCombate),
  CONSTRAINT fk_DadosVelocidade_Participante FOREIGN KEY (ParticipanteCombateIdParticipante) REFERENCES ParticipanteCombate (idParticipante),
  CONSTRAINT fk_DadosVelocidade_Pagina FOREIGN KEY (PaginasCombateIdPagina) REFERENCES PaginasCombate (idPagina),
  CONSTRAINT fk_DadosVelocidade_SlotAlvo FOREIGN KEY (SlotAlvoIdSlot) REFERENCES DadosVelocidade (idSlot) ON DELETE SET NULL
);

CREATE TABLE inimigoHasPassiva (
  InimigoIdInimigo int NOT NULL,
  PassivaIdPassiva int NOT NULL,
  PRIMARY KEY (InimigoIdInimigo, PassivaIdPassiva),
  KEY fk_Inimigo_has_Passiva_Passiva1_idx (PassivaIdPassiva),
  KEY fk_Inimigo_has_Passiva_Inimigo1_idx (InimigoIdInimigo),
  CONSTRAINT fk_Inimigo_has_Passiva_Inimigo1 FOREIGN KEY (InimigoIdInimigo) REFERENCES Inimigo (idInimigo),
  CONSTRAINT fk_Inimigo_has_Passiva_Passiva1 FOREIGN KEY (PassivaIdPassiva) REFERENCES Passiva (idPassiva)
);


CREATE TABLE livros_has_paginas_combate (
  Livros_idLivro int NOT NULL,
  Paginas_Combate_idPagina int NOT NULL,
  quantidade_cartas int NOT NULL,
  PRIMARY KEY (Livros_idLivro,Paginas_Combate_idPagina),
  KEY fk_Livros_has_Paginas_Combate_Paginas_Combate1_idx (Paginas_Combate_idPagina),
  KEY fk_Livros_has_Paginas_Combate_Livros1_idx (Livros_idLivro),
  CONSTRAINT fk_Livros_has_Paginas_Combate_Livros1 FOREIGN KEY (Livros_idLivro) REFERENCES Livros (idLivro),
  CONSTRAINT fk_Livros_has_Paginas_Combate_Paginas_Combate1 FOREIGN KEY (Paginas_Combate_idPagina) REFERENCES PaginasCombate (idPagina)
);

CREATE TABLE livros_has_passiva (
  Livros_idLivro int NOT NULL,
  Passiva_idPassiva int NOT NULL,
  custo_atribuido int NOT NULL,
  PRIMARY KEY (Livros_idLivro,Passiva_idPassiva),
  KEY fk_Livros_has_Passiva_Passiva1_idx (Passiva_idPassiva),
  KEY fk_Livros_has_Passiva_Livros1_idx (Livros_idLivro),
  CONSTRAINT fk_Livros_has_Passiva_Livros1 FOREIGN KEY (Livros_idLivro) REFERENCES Livros (idLivro),
  CONSTRAINT fk_Livros_has_Passiva_Passiva1 FOREIGN KEY (Passiva_idPassiva) REFERENCES Passiva (idPassiva)
);

CREATE TABLE paginas_combate_has_efeito (
  Paginas_Combate_idPagina int NOT NULL,
  Efeito_idEfeito int NOT NULL,
  PRIMARY KEY (Paginas_Combate_idPagina,Efeito_idEfeito),
  KEY fk_Paginas_Combate_has_Efeito_Efeito1_idx (Efeito_idEfeito),
  KEY fk_Paginas_Combate_has_Efeito_Paginas_Combate1_idx (Paginas_Combate_idPagina),
  CONSTRAINT fk_Paginas_Combate_has_Efeito_Efeito1 FOREIGN KEY (Efeito_idEfeito) REFERENCES Efeito (idEfeito),
  CONSTRAINT fk_Paginas_Combate_has_Efeito_Paginas_Combate1 FOREIGN KEY (Paginas_Combate_idPagina) REFERENCES PaginasCombate (idPagina)
);

CREATE TABLE save_game_has_combate (
  Save_game_idSave int NOT NULL,
  Combate_idCombate int NOT NULL,
  venceu_combate tinyint NOT NULL,
  PRIMARY KEY (Save_game_idSave,Combate_idCombate),
  KEY fk_Save_game_has_Combate_Combate1_idx (Combate_idCombate),
  KEY fk_Save_game_has_Combate_Save_game1_idx (Save_game_idSave),
  CONSTRAINT fk_Save_game_has_Combate_Combate1 FOREIGN KEY (Combate_idCombate) REFERENCES Combate (idCombate),
  CONSTRAINT fk_Save_game_has_Combate_Save_game1 FOREIGN KEY (Save_game_idSave) REFERENCES SaveGame (idSave)
);

CREATE TABLE save_game_has_objeto (
  Save_game_idSave int NOT NULL,
  Objeto_idObjeto int NOT NULL,
  Foi_interagido tinyint NOT NULL,
  PRIMARY KEY (Save_game_idSave,Objeto_idObjeto),
  KEY fk_Save_game_has_Objeto_Objeto1_idx (Objeto_idObjeto),
  KEY fk_Save_game_has_Objeto_Save_game1_idx (Save_game_idSave),
  CONSTRAINT fk_Save_game_has_Objeto_Objeto1 FOREIGN KEY (Objeto_idObjeto) REFERENCES Objeto (idObjeto),
  CONSTRAINT fk_Save_game_has_Objeto_Save_game1 FOREIGN KEY (Save_game_idSave) REFERENCES SaveGame (idSave)
);

CREATE TABLE save_game_has_paginas (
  Save_game_idSave int NOT NULL,
  Paginas_Combate_idPagina int NOT NULL,
  quantidade int NOT NULL DEFAULT 1,
  quantidade_no_deck int NOT NULL DEFAULT 0,
  PRIMARY KEY (Save_game_idSave, Paginas_Combate_idPagina),
  KEY fk_Save_game_has_Paginas_Paginas_idx (Paginas_Combate_idPagina),
  CONSTRAINT fk_Save_game_has_Paginas_Save FOREIGN KEY (Save_game_idSave)
    REFERENCES SaveGame (idSave) ON DELETE CASCADE,
  CONSTRAINT fk_Save_game_has_Paginas_Paginas FOREIGN KEY (Paginas_Combate_idPagina)
    REFERENCES PaginasCombate (idPagina)
);

INSERT INTO Npc (idNPC, nome, AreaIdArea) VALUES (1, '???', NULL);
INSERT INTO Npc (idNPC, nome, AreaIdArea) VALUES (2, 'Danton', NULL);

INSERT INTO Area (IdArea, AreaNome) VALUES
(1, 'ApartamentoDanton'),
(2, 'BackStreetsForaApartamento');

-- Paginas compartilhadas. inicial = 1
INSERT INTO PaginasCombate (idPagina, nome, custo_luz, Descricao, caminhoImagem, inicial) VALUES
(1, 'Light Attack', 1, 'Um corte rápido seguido de um recuo.', '/Imagens/PageLightAttack.png', 1),
(2, 'Light Defense', 1, 'Postura defensiva básica para segurar impactos.', '/Imagens/PageLightDefense.png', 1),
(3, 'Thrust', 1, 'Uma estocada direta e precisa.', '/Imagens/PageThrust.png', 1),
(4, 'Focused Strikes', 3, 'Sequência concentrada de três golpes.', '/Imagens/PageFocusedStrikes.png', 1);

-- Exclusivas do Danton. inicial = 1
INSERT INTO PaginasCombate (idPagina, nome, custo_luz, Descricao, caminhoImagem, inicial) VALUES
(5, 'Quickness', 1, 'Desvia com agilidade e contra-ataca.', '/Imagens/PageQuickness.png', 1),
(6, 'Wallop', 2, 'Golpe pesado para quebrar a postura do oponente.', '/Imagens/PageWallop.png', 1),
(7, 'Time for a Little Test', 3, 'golpe pesado usado para quebrar ofensivas "O que acha de testar suas capacidades?"', '/Imagens/PageTimeForALittleTest.png', 1);

-- Exclusivas do Roland. inicial = 0
INSERT INTO PaginasCombate (idPagina, nome, custo_luz, Descricao, caminhoImagem, inicial) VALUES
(8, 'Commandering', 2, 'Aplica pressão durante a luta.', '/Imagens/PageCommandering.png', 0),
(9, 'Fend This Off If You Can', 3, 'golpe pesado usada para quebrar defensivas "Que interesante, talves aguente isso aqui?"', '/Imagens/PageFendThisOff.png', 0),
(10, 'Durandal', 3, 'The Black Silence corta sem hesitar. "Angelica..."', '/Imagens/PageDurandal.png', 0);

INSERT INTO DadoPagina (PaginasCombateIdPagina, ordem, valorMin, valorMax, tipoDano) VALUES
-- 1: Light Attack (1 Luz)
(1, 1, 2, 4, 'CORTE'),
(1, 2, 2, 4, 'ESQUIVA'),
-- 2: Light Defense (1 Luz)
(2, 1, 3, 5, 'BLOQUEIO'),
(2, 2, 2, 5, 'BLOQUEIO'),
-- 3: Thrust (1 Luz)
(3, 1, 3, 6, 'PERFURACAO'),
-- 4: Focused Strikes (3 Luz)
(4, 1, 3, 5, 'CORTE'),
(4, 2, 3, 5, 'CORTE'),
(4, 3, 3, 6, 'PERFURACAO'),
-- 5: Quickness (1 Luz - Danton)
(5, 1, 3, 5, 'ESQUIVA'),
(5, 2, 3, 5, 'PERFURACAO'),
-- 6: Wallop (2 Luz - Danton)
(6, 1, 3, 6, 'PERFURACAO'),
(6, 2, 3, 6, 'PERFURACAO'),
-- 7: Time for a Little Test (3 Luz - Danton)
(7, 1, 6, 10, 'CORTE'),
(7, 2, 6, 10, 'PERFURACAO'),
(7, 3, 7, 11, 'CORTE'),
-- 8: Commandering (3 Luz - Roland)
(8, 1, 2, 4, 'CORTE'),
(8, 2, 2, 5, 'BLOQUEIO'),
(8, 3, 2, 4, 'CONTUSAO'),
-- 9: Fend This Off If You Can (3 Luz - Roland)
(9, 1, 3, 6, 'CONTUSAO'),
(9, 2, 3, 7, 'CORTE'),
-- 10: Durandal (3 Luz - Roland Fase 2)
(10, 1, 6, 10, 'CORTE'),
(10, 2, 6, 10, 'CORTE'),
(10, 3, 7, 11, 'PERFURACAO');

INSERT INTO Danton (idDanton, hpMax, LuzMax, RankingFixer, PosicaoX, PosicaoY, PosturaMax, FitaIdFita, AreaIdArea)
VALUES (1, 100, 3, '9', 500, 420, 50, NULL, 1)
ON DUPLICATE KEY UPDATE hpMax = 100, LuzMax = 3, PosturaMax = 50;

INSERT INTO Inimigo (idInimigo, nome, hpMax, LuzMax, Postura)
VALUES (1, 'Roland', 100, 3, 65)
ON DUPLICATE KEY UPDATE nome = 'Roland', hpMax = 100, LuzMax = 3, Postura = 65;

INSERT INTO ResistenciaInimigo (InimigoIdInimigo, tipoDano, multHp, multStagger) VALUES
(1, 'CORTE', 0.8, 0.8),
(1, 'PERFURACAO', 1.0, 1.0),
(1, 'CONTUSAO', 1.2, 1.2)
ON DUPLICATE KEY UPDATE multHp = VALUES(multHp), multStagger = VALUES(multStagger);

INSERT INTO Passiva (idPassiva, nomeInterno, descricao)
VALUES (1, 'The_Black_Silence', 'Abaixo de 50 HP, recupera toda a postura e ganha +2 no dado de velocidade e +1 no dado ofensivo. "Vejo que tenho que ser mais serio."')
ON DUPLICATE KEY UPDATE nomeInterno = 'The_Black_Silence';

INSERT IGNORE INTO inimigoHasPassiva (InimigoIdInimigo, PassivaIdPassiva) VALUES (1, 1);

INSERT INTO Dialogo (idDialogo, texto, NPCIdNPC) VALUES
(1, 'Diga-me, o que torna uma pessoa importante?', 1),
(2, 'Será a força que ela possui? Um motivo para proteger alguém? Os sacrifícios feitos ao longo do caminho?', 1),
(3, 'Nesta cidade, as pessoas recebem um valor antes mesmo de terem a chance de provar o seu próprio mérito', 1),
(4, 'Alguns nascem em uma vida de privilégios; outros passam a vida inteira apenas tentando ver o dia de amanhã.', 1),
(5, 'E, ainda assim, mesmo aqueles que parecem não ter importância alguma carregam algo consigo.', 1),
(6, 'Um desejo, um arrependimento ou até mesmo um sonho do qual não conseguem abrir mão.', 1),
(7, 'Agora, o que você fará de si mesmo?', 1),
(8, 'Conceda a sua importância a esta cidade.', 1);

INSERT INTO Dialogo (idDialogo, texto, NPCIdNPC) VALUES
(9, '...Mas oque?', 2),
(10, 'Mais um sonho estranho...', 2),
(11, 'Mesmo assim não deve ser nada importante, eu dormi demais essa noite', 2),
(12, 'Ah que legal, já é tarde, acho que eu vou estar atraso para o meu contrato.', 2),
(13, 'Então acho melhor eu ir movendo, né?', 2),
(14, 'Agora, o que você fará de si mesmo?', 2);

INSERT INTO Objeto (idObjeto, nome, interativo, AreaIdArea) VALUES
(1, 'Sofá', true, 1),
(2, 'Mesa', true, 1),
(3, 'Vaso', true, 1),
(4, 'Cabideiro', true, 1);