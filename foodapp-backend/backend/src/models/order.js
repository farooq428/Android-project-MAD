const mongoose = require('mongoose');

const orderItemSchema = new mongoose.Schema({
  product: { type: mongoose.Schema.Types.ObjectId, ref: 'Product', required: true },
  seller: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  name: { type: String, required: true },
  price: { type: Number, required: true, min: 1 },
  quantity: { type: Number, required: true, min: 1, max: 99 },
  lineTotal: { type: Number, required: true, min: 1 }
}, { _id: false });

const sellerOrderSchema = new mongoose.Schema({
  seller: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  sellerName: { type: String, required: true },
  status: { type: String, enum: ['Placed', 'Accepted', 'Preparing', 'Ready'], default: 'Placed' }
}, { _id: false });

const orderSchema = new mongoose.Schema({
  customer: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true, index: true },
  customerName: { type: String, required: true, trim: true, maxlength: 100 },
  customerPhone: { type: String, required: true, trim: true, maxlength: 24 },
  deliveryAddress: { type: String, required: true, trim: true, maxlength: 500 },
  items: { type: [orderItemSchema], required: true, validate: items => items.length > 0 },
  sellerOrders: { type: [sellerOrderSchema], required: true },
  totalAmount: { type: Number, required: true, min: 1 },
  status: { type: String, enum: ['Placed', 'Accepted', 'Preparing', 'Ready'], default: 'Placed' }
}, { timestamps: true, versionKey: false });

orderSchema.index({ 'sellerOrders.seller': 1, createdAt: -1 });
module.exports = mongoose.model('Order', orderSchema);