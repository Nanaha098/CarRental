-- ============================================================
-- CarRental - Seed du lieu anh bo sung (gallery) cho cac xe chinh
-- Thu muc anh: web/images/cars/  (file .jpg dung ten ben duoi)
-- Chay 1 lan: moi INSERT la idempotent (khong them trung neu chay lai)
-- ============================================================

-- 1) Dam bao khong co xe nao de trong anh chinh
UPDATE cars SET image = 'default-car.jpg' WHERE image IS NULL OR TRIM(image) = '';

-- 2) Chen anh gallery cho cac xe chinh (goc truoc / ben / sau)
INSERT INTO car_images (car_id, image_url, display_order)
SELECT x.car_id, x.image_url, x.display_order
FROM (
  SELECT 1 AS car_id, 'vios-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 1 AS car_id, 'vios-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 1 AS car_id, 'vios-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 2 AS car_id, 'tucson-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 2 AS car_id, 'tucson-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 2 AS car_id, 'tucson-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 3 AS car_id, 'city-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 3 AS car_id, 'city-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 3 AS car_id, 'city-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 4 AS car_id, 'cx5-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 4 AS car_id, 'cx5-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 4 AS car_id, 'cx5-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 5 AS car_id, 'innova-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 5 AS car_id, 'innova-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 5 AS car_id, 'innova-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 6 AS car_id, 'ranger-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 6 AS car_id, 'ranger-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 6 AS car_id, 'ranger-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 30006 AS car_id, 'fortuner-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 30006 AS car_id, 'fortuner-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 30006 AS car_id, 'fortuner-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 30007 AS car_id, 'everest-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 30007 AS car_id, 'everest-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 30007 AS car_id, 'everest-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 8 AS car_id, 'vf8-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 8 AS car_id, 'vf8-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 8 AS car_id, 'vf8-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 30017 AS car_id, 'c300-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 30017 AS car_id, 'c300-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 30017 AS car_id, 'c300-demo-rear.jpg' AS image_url, 3 AS display_order UNION ALL
  SELECT 30012 AS car_id, 'carnival-demo-front.jpg' AS image_url, 1 AS display_order UNION ALL
  SELECT 30012 AS car_id, 'carnival-demo-side.jpg' AS image_url, 2 AS display_order UNION ALL
  SELECT 30012 AS car_id, 'carnival-demo-rear.jpg' AS image_url, 3 AS display_order
) AS x
WHERE NOT EXISTS (
  SELECT 1 FROM car_images c
  WHERE c.car_id = x.car_id AND c.image_url = x.image_url
);

-- 3) Kiem tra lai: SELECT car_id, image_url, display_order FROM car_images ORDER BY car_id, display_order;
