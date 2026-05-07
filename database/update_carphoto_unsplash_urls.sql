-- 将车辆照片改为 Unsplash 外链（Unsplash License，适合课程演示）
-- 每辆车两条记录统一为同一张主图，避免本地 /uploads/ 路径 404
-- 执行: mysql -u root -p your_db < database/update_carphoto_unsplash_urls.sql

USE itheima;

UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1583121274602-3e2820c69888?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 1;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1623868245742-9bd705744390?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 2;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 3;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1555215695-3005980ad54e?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 4;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1618843479313-40f8afb868d7?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 5;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 6;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 7;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1593941707882-a5bba14938c7?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 8;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 9;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 10;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1519494026892-80bbd2d6fd0d?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 11;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1617788138047-259a6451056b?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 12;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1609521265029-d4096e167271?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 13;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1619407428880-61f7849225e9?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 14;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 15;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1563720360172-67b8f3dce741?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 16;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1580273916550-e323be2ae537?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 17;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1503376768306-61e29dad1e48?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 18;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1617469767053-d3b523a0b982?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 19;
UPDATE carphoto SET photo_url = 'https://images.unsplash.com/photo-1550355291-bbee04a92027?auto=format&fit=crop&w=1200&q=80' WHERE car_id = 20;
