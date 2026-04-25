-- USERS
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(100) NOT NULL,
                       email VARCHAR(150) UNIQUE NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- PHONES
CREATE TABLE phones (
                        id BIGSERIAL PRIMARY KEY,
                        brand VARCHAR(100) NOT NULL,
                        model VARCHAR(100) NOT NULL,
                        price NUMERIC(10,2) NOT NULL,
                        condition VARCHAR(50) NOT NULL,
                        description TEXT,
                        update_years INT,
                        display_details TEXT,
                        extra_description TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- SPECIFICATIONS (1-1 with phone)
CREATE TABLE specifications (
                                id BIGSERIAL PRIMARY KEY,
                                phone_id BIGINT UNIQUE,
                                ram VARCHAR(50),
                                storage VARCHAR(50),
                                battery VARCHAR(50),
                                camera VARCHAR(50),
                                CONSTRAINT fk_spec_phone
                                    FOREIGN KEY (phone_id)
                                        REFERENCES phones(id)
                                        ON DELETE CASCADE
);

-- IMAGES (1-MANY)
CREATE TABLE images (
                        id BIGSERIAL PRIMARY KEY,
                        phone_id BIGINT,
                        image_url TEXT NOT NULL,
                        CONSTRAINT fk_image_phone
                            FOREIGN KEY (phone_id)
                                REFERENCES phones(id)
                                ON DELETE CASCADE
);

-- CONTACT INFO (1-1)
CREATE TABLE contact_info (
                              id BIGSERIAL PRIMARY KEY,
                              phone_id BIGINT UNIQUE,
                              phone_number VARCHAR(20),
                              whatsapp_number VARCHAR(20),
                              CONSTRAINT fk_contact_phone
                                  FOREIGN KEY (phone_id)
                                      REFERENCES phones(id)
                                      ON DELETE CASCADE
);

-- REVIEWS
CREATE TABLE reviews (
                         id BIGSERIAL PRIMARY KEY,
                         phone_id BIGINT,
                         user_id BIGINT,
                         rating INT CHECK (rating BETWEEN 1 AND 5),
                         comment TEXT,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT fk_review_phone
                             FOREIGN KEY (phone_id)
                                 REFERENCES phones(id)
                                 ON DELETE CASCADE,
                         CONSTRAINT fk_review_user
                             FOREIGN KEY (user_id)
                                 REFERENCES users(id)
                                 ON DELETE CASCADE
);