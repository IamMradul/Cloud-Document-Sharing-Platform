create table users (
  id uuid primary key,
  name varchar(120) not null,
  email varchar(180) not null unique,
  password_hash varchar(255) not null,
  avatar_url varchar(500),
  storage_quota bigint not null,
  storage_used bigint not null,
  created_at timestamp not null,
  updated_at timestamp not null
);

create table folders (
  id uuid primary key,
  name varchar(180) not null,
  parent_id uuid null,
  owner_id uuid not null references users(id),
  created_at timestamp not null,
  updated_at timestamp not null
);

create table files (
  id uuid primary key,
  name varchar(255) not null,
  mime_type varchar(255) not null,
  size bigint not null,
  minio_object_key varchar(500) not null,
  folder_id uuid null references folders(id),
  owner_id uuid not null references users(id),
  is_deleted boolean not null,
  deleted_at timestamp null,
  created_at timestamp not null,
  updated_at timestamp not null
);

create table shares (
  id uuid primary key,
  file_id uuid not null references files(id),
  shared_by uuid not null references users(id),
  shared_with uuid not null references users(id),
  role varchar(40) not null,
  created_at timestamp not null
);

create table public_links (
  id uuid primary key,
  file_id uuid not null references files(id),
  token varchar(100) not null unique,
  expires_at timestamp not null,
  is_active boolean not null
);

create table activity_logs (
  id uuid primary key,
  user_id uuid not null references users(id),
  file_id uuid null references files(id),
  action varchar(50) not null,
  metadata text,
  created_at timestamp not null
);

create index idx_files_owner_deleted on files(owner_id, is_deleted);
create index idx_folders_owner_parent on folders(owner_id, parent_id);
create index idx_activity_user_created on activity_logs(user_id, created_at desc);
