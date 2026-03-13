create table if not exists repo_personen_dto
(
    name                   varchar primary key
);

create table if not exists repo_gruppen_dto
(
    id                     serial primary key,
    name                   varchar                      NOT NULL,
    personen               varchar                      NOT NULL,
    is_open_for_transaktionen boolean                   NOT NULL,
    ausgaben               varchar                      NOT NULL
);

create table if not exists repo_ausgaben_dto
(
    id                              serial primary key,
    glaeubiger                      varchar                      NOT NULL,
    schuldner                       varchar                      NOT NULL,
    betrag                            double precision             NOT NULL,
    grund                           varchar                      NOT NULL
);

INSERT INTO repo_personen_dto(name) VALUES ('Gandalf');
INSERT INTO repo_personen_dto(name) VALUES ('Galadriel');