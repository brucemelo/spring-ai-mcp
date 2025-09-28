CREATE TABLE IF NOT EXISTS dog (
   id SERIAL PRIMARY KEY,
   name VARCHAR(255),
   owner VARCHAR(255),
   description TEXT
);

INSERT INTO dog (id, name, owner, description)
VALUES
(1, 'Buddy', 'Pooch Palace Oslo', 'Gentle golden retriever, great with kids'),
(2, 'Luna', 'Pooch Palace Paris', 'Energetic border collie who loves to run'),
(3, 'Max', 'Pooch Palace Tokyo', 'Playful labrador mix, loves fetch and swimming'),
(4, 'Bella', 'Pooch Palace London', 'Calm and friendly beagle, perfect for apartments')
ON CONFLICT DO NOTHING;