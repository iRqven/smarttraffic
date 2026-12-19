-- Colonna nullable: le righe preesistenti restano NULL (lette come "Non indicato"); i nuovi interventi valorizzano sempre il motivo (obbligatorio nel dominio).
ALTER TABLE intervento ADD COLUMN motivo VARCHAR(500);
