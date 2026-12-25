ALTER TABLE pet ADD COLUMN microchip_id VARCHAR(30);

CREATE UNIQUE INDEX pet_microchip_id_uq
  ON pet (microchip_id)
  WHERE microchip_id IS NOT NULL;
