\set ON_ERROR_STOP on

\connect identity_db

INSERT INTO users (username, email, password_hash, role)
VALUES
    ('Turathna Admin', 'admin@turathna.test',
     '$2a$10$8Oie3asF9V1AflK7aHznLON6G1yJc6pXfSaRbqUOL4gKi.NDXop5W', 'ADMIN'),
    ('Publisher One', 'publisher1@turathna.test',
     '$2a$10$3VlLfuTyxM9e/0e/rQgvgu5IS2Vo3MxUSfP2wpAzUJ2vAfiIRP3u6', 'PUBLISHER'),
    ('Publisher Two', 'publisher2@turathna.test',
     '$2a$10$3s31UfRN4.tef0V5jwQhnuAmtFMZphlDa7h5O1EQD4GYJAg4Kuv0u', 'PUBLISHER')
ON CONFLICT (email) DO UPDATE
SET username = EXCLUDED.username,
    password_hash = EXCLUDED.password_hash,
    role = EXCLUDED.role;

SELECT id AS admin_id FROM users WHERE email = 'admin@turathna.test' \gset demo_
SELECT id AS publisher1_id FROM users WHERE email = 'publisher1@turathna.test' \gset demo_
SELECT id AS publisher2_id FROM users WHERE email = 'publisher2@turathna.test' \gset demo_

\connect discovery_db

INSERT INTO places (title, description, location)
SELECT 'Pyramids of Giza',
       'A monumental ancient Egyptian pyramid complex on the Giza Plateau.',
       'Giza, Egypt'
WHERE NOT EXISTS (
    SELECT 1 FROM places
    WHERE title = 'Pyramids of Giza' AND location = 'Giza, Egypt'
);

INSERT INTO places (title, description, location)
SELECT 'Karnak Temple',
       'A vast temple complex that grew over many centuries in ancient Thebes.',
       'Luxor, Egypt'
WHERE NOT EXISTS (
    SELECT 1 FROM places
    WHERE title = 'Karnak Temple' AND location = 'Luxor, Egypt'
);

INSERT INTO places (title, description, location)
SELECT 'Citadel of Qaitbay',
       'A 15th-century fortress standing on Alexandria''s Mediterranean coast.',
       'Alexandria, Egypt'
WHERE NOT EXISTS (
    SELECT 1 FROM places
    WHERE title = 'Citadel of Qaitbay' AND location = 'Alexandria, Egypt'
);

SELECT id AS giza_id FROM places
WHERE title = 'Pyramids of Giza' AND location = 'Giza, Egypt'
ORDER BY id LIMIT 1 \gset demo_
SELECT id AS karnak_id FROM places
WHERE title = 'Karnak Temple' AND location = 'Luxor, Egypt'
ORDER BY id LIMIT 1 \gset demo_
SELECT id AS qaitbay_id FROM places
WHERE title = 'Citadel of Qaitbay' AND location = 'Alexandria, Egypt'
ORDER BY id LIMIT 1 \gset demo_

INSERT INTO posts (title, body, place_id, source_event_id)
SELECT 'The Pyramids and the Giza Plateau',
       'The Giza pyramid complex includes the pyramids of Khufu, Khafre, and Menkaure, together with associated monuments on the plateau.',
       :demo_giza_id,
       'demo-seed:giza-pyramids'
WHERE NOT EXISTS (
    SELECT 1 FROM posts WHERE source_event_id = 'demo-seed:giza-pyramids'
);

INSERT INTO posts (title, body, place_id, source_event_id)
SELECT 'Karnak and ancient Thebes',
       'Karnak formed part of the monumental religious landscape of ancient Thebes, whose remains span the east and west banks of the Nile.',
       :demo_karnak_id,
       'demo-seed:karnak-thebes'
WHERE NOT EXISTS (
    SELECT 1 FROM posts WHERE source_event_id = 'demo-seed:karnak-thebes'
);

SELECT id AS giza_post_id FROM posts
WHERE source_event_id = 'demo-seed:giza-pyramids' \gset demo_
SELECT id AS karnak_post_id FROM posts
WHERE source_event_id = 'demo-seed:karnak-thebes' \gset demo_

INSERT INTO source_citations (reference_text, url, post_id)
SELECT 'UNESCO World Heritage Centre: Memphis and its Necropolis – the Pyramid Fields from Giza to Dahshur.',
       'https://whc.unesco.org/en/list/86/',
       :demo_giza_post_id
WHERE NOT EXISTS (
    SELECT 1 FROM source_citations
    WHERE post_id = :demo_giza_post_id AND url = 'https://whc.unesco.org/en/list/86/'
);

INSERT INTO source_citations (reference_text, url, post_id)
SELECT 'UNESCO World Heritage Centre: Ancient Thebes with its Necropolis.',
       'https://whc.unesco.org/en/list/87/',
       :demo_karnak_post_id
WHERE NOT EXISTS (
    SELECT 1 FROM source_citations
    WHERE post_id = :demo_karnak_post_id AND url = 'https://whc.unesco.org/en/list/87/'
);

\connect moderation_db

INSERT INTO post_submissions (
    title, body, author_id, place_id, status, submitted_at, version
)
SELECT 'A walk through the Giza Plateau',
       'This draft describes the layout of the Giza monuments and how visitors can understand the site in context.',
       :demo_publisher1_id, :demo_giza_id, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '2 days', 0
WHERE NOT EXISTS (
    SELECT 1 FROM post_submissions
    WHERE title = 'A walk through the Giza Plateau'
      AND author_id = :demo_publisher1_id
);

INSERT INTO post_submissions (
    title, body, author_id, place_id, status, submitted_at, version
)
SELECT 'Karnak: layers of a temple city',
       'This draft introduces the successive building phases and ceremonial spaces of the Karnak temple complex.',
       :demo_publisher2_id, :demo_karnak_id, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '1 day', 0
WHERE NOT EXISTS (
    SELECT 1 FROM post_submissions
    WHERE title = 'Karnak: layers of a temple city'
      AND author_id = :demo_publisher2_id
);

SELECT id AS giza_submission_id FROM post_submissions
WHERE title = 'A walk through the Giza Plateau'
  AND author_id = :demo_publisher1_id \gset demo_
SELECT id AS karnak_submission_id FROM post_submissions
WHERE title = 'Karnak: layers of a temple city'
  AND author_id = :demo_publisher2_id \gset demo_

INSERT INTO submission_citations (submission_id, reference_text, url)
SELECT :demo_giza_submission_id,
       'UNESCO World Heritage Centre: Memphis and its Necropolis.',
       'https://whc.unesco.org/en/list/86/'
WHERE NOT EXISTS (
    SELECT 1 FROM submission_citations
    WHERE submission_id = :demo_giza_submission_id
      AND url = 'https://whc.unesco.org/en/list/86/'
);

INSERT INTO submission_citations (submission_id, reference_text, url)
SELECT :demo_karnak_submission_id,
       'UNESCO World Heritage Centre: Ancient Thebes with its Necropolis.',
       'https://whc.unesco.org/en/list/87/'
WHERE NOT EXISTS (
    SELECT 1 FROM submission_citations
    WHERE submission_id = :demo_karnak_submission_id
      AND url = 'https://whc.unesco.org/en/list/87/'
);

\connect travel_db

INSERT INTO visits (user_id, place_id, visit_date)
SELECT :demo_publisher1_id, :demo_giza_id, CURRENT_TIMESTAMP - INTERVAL '12 days'
WHERE NOT EXISTS (
    SELECT 1 FROM visits
    WHERE user_id = :demo_publisher1_id AND place_id = :demo_giza_id
);

INSERT INTO visits (user_id, place_id, visit_date)
SELECT :demo_publisher2_id, :demo_karnak_id, CURRENT_TIMESTAMP - INTERVAL '5 days'
WHERE NOT EXISTS (
    SELECT 1 FROM visits
    WHERE user_id = :demo_publisher2_id AND place_id = :demo_karnak_id
);

INSERT INTO travel_programs (title, description, creator_user_id, created_at)
SELECT 'Cairo and Giza Heritage',
       'A sample itinerary connecting major historic sites in Cairo and Giza.',
       :demo_publisher1_id,
       CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM travel_programs
    WHERE title = 'Cairo and Giza Heritage'
      AND creator_user_id = :demo_publisher1_id
);

SELECT id AS program_id FROM travel_programs
WHERE title = 'Cairo and Giza Heritage'
  AND creator_user_id = :demo_publisher1_id \gset demo_

INSERT INTO travel_program_places (travel_program_id, place_id, position)
SELECT :demo_program_id, :demo_giza_id, 1
WHERE NOT EXISTS (
    SELECT 1 FROM travel_program_places
    WHERE travel_program_id = :demo_program_id AND place_id = :demo_giza_id
);

INSERT INTO travel_program_places (travel_program_id, place_id, position)
SELECT :demo_program_id, :demo_qaitbay_id, 2
WHERE NOT EXISTS (
    SELECT 1 FROM travel_program_places
    WHERE travel_program_id = :demo_program_id AND place_id = :demo_qaitbay_id
);
