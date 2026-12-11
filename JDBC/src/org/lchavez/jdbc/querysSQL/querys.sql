drop table if exists productos;
create table productos(
    idProducto bigint generated always as identity primary key,
    nombre varchar(100) not null,
    precio numeric(10,2) not null,
    creado timestamp not null default current_timestamp
);

insert into productos(nombre,precio) values ('escritorio',7500.32), ('silla',4500);

select * from productos;