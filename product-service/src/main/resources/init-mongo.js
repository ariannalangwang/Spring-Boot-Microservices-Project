// MongoDB initialization script for product-service
// This script runs when the MongoDB container starts and creates initial Disney products

// Switch to the product-service database
db = db.getSiblingDB('product-service');

// Create the product collection and insert 3 Disney products
db.product.insertMany([
  {
    name: "Mickey Mouse Plush Toy",
    description: "Classic Mickey Mouse soft plush toy, perfect for Disney fans of all ages. Made with premium materials and authentic Disney design.",
    skuCode: "DISNEY-MICKEY-001",
    price: NumberDecimal("24.99"),
    quantity: 100,
    pictureUrl: "https://images.disney.com/mickey-mouse-plush.jpg"
  },
  {
    name: "Frozen Elsa Costume",
    description: "Beautiful Elsa dress-up costume from Disney's Frozen. Includes shimmering blue dress with snowflake details and matching accessories.",
    skuCode: "DISNEY-ELSA-002",
    price: NumberDecimal("39.99"),
    quantity: 100,
    pictureUrl: "https://images.disney.com/frozen-elsa-costume.jpg"
  },
  {
    name: "Princess Castle Playset",
    description: "Magical Princess castle playset with multiple rooms, furniture, and accessories. Features lights and sounds for immersive play.",
    skuCode: "DISNEY-CASTLE-003",
    price: NumberDecimal("89.99"),
    quantity: 100,
    pictureUrl: "https://images.disney.com/princess-castle-playset.jpg"
  }
]);

// Create index on skuCode for uniqueness (as defined in the Product entity)
db.product.createIndex({ "skuCode": 1 }, { unique: true });

print("Successfully initialized product-service database with Disney products");
