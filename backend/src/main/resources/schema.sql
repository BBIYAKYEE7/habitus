create table if not exists admin_user (
    username text primary key,
    password_hash text not null,
    created_at timestamptz not null default now()
);

create table if not exists admin_session (
    token_hash text primary key,
    username text not null references admin_user(username) on delete cascade,
    csrf_token text not null,
    expires_at timestamptz not null,
    created_at timestamptz not null default now()
);

create index if not exists admin_session_expires_at_idx on admin_session (expires_at);

create table if not exists content (
    content_key text primary key,
    content_value jsonb not null,
    updated_at timestamptz not null default now()
);

create table if not exists archive_video (
    id text primary key,
    name text not null,
    artist text not null,
    youtube_url text,
    drum_youtube_url text,
    sort_order integer not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists archive_video_sort_order_idx on archive_video (sort_order, id);
