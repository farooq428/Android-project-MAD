const mongoose = require('mongoose');

const productSchema = new mongoose.Schema({
  seller: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true, index: true },
  name: { type: String, required: true, trim: true, maxlength: 120 },
  description: { type: String, required: true, trim: true, maxlength: 1000 },
  price: { type: Number, required: true, min: 1, max: 100000000, validate: Number.isSafeInteger },
  category: { type: String, required: true, trim: true, maxlength: 60 },
  isActive: { type: Boolean, default: true }
}, { timestamps: true, versionKey: false });

productSchema.index({ isActive: 1, category: 1, name: 1 });
module.exports = mongoose.model('Product', productSchema);