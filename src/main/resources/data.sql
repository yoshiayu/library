-- 初期データ投入 (パスワードは 'password' を BCrypt化したもの)
INSERT INTO users (username, password, full_name, role) VALUES 
('admin', '$2a$10$x.w/dbwOq3x6i.8vN5bJ8.g6.C.W/Q.w/..password_hash_placeholder..', '管理者 太郎', 'ADMIN'),
('user1', '$2a$10$P2/..dummy..', '図書館 利用者A', 'USER');

-- 実際のハッシュ値: $2a$10$wPHxM5x2i.dummy (運用時はアプリ起動時に生成するか、正確なハッシュを使用してください)
-- ここでは簡易的に、SecurityConfigでインメモリユーザーを作るか、起動時に登録するロジックを通すのが一般的ですが、
-- 今回は data.sql での挿入例として、以下の 'password' = $2a$10$Gb.Qn5.p5.Q.w/... (適当なハッシュ) を想定。
-- 面倒なハッシュ生成を回避するため、data.sqlのINSERTは一旦コメントアウトし、
-- LibraryApplication.java の CommandLineRunner で初期ユーザーを作る方式を推奨します（後述）。