CREATE TABLE image (
    id uuid PRIMARY KEY,
    storage_key text NOT NULL UNIQUE,
    uploader_id uuid NOT NULL REFERENCES "user"(id),
    source text NOT NULL CHECK (source IN ('CAMERA', 'WEB_CAPTURE', 'LIBRARY')),
    content_type text NOT NULL,
    size_bytes bigint NOT NULL CHECK (size_bytes > 0),
    width int NOT NULL CHECK (width > 0),
    height int NOT NULL CHECK (height > 0),
    captured_at timestamptz NULL,
    lat double precision NULL,
    lng double precision NULL,
    received_at timestamptz NOT NULL,
    hidden_at timestamptz NULL,
    purge_after timestamptz NULL,
    cleaned_at timestamptz NULL,
    CONSTRAINT chk_image_lat_lng_pair CHECK (
        (lat IS NULL AND lng IS NULL)
        OR (lat IS NOT NULL AND lng IS NOT NULL AND lat BETWEEN -90 AND 90 AND lng BETWEEN -180 AND 180)
    )
);

CREATE INDEX idx_image_uploader_received_at
    ON image (uploader_id, received_at DESC);

CREATE INDEX idx_image_unattached_cleanup
    ON image (received_at ASC)
    WHERE cleaned_at IS NULL;

CREATE INDEX idx_image_purge_after
    ON image (purge_after ASC)
    WHERE purge_after IS NOT NULL AND cleaned_at IS NULL;
