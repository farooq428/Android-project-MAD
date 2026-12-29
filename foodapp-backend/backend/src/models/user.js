const mongoose = require('mongoose');

const userSchema = new mongoose.Schema({
  name: { type: String, required: true, trim: true, maxlength: 100 },
  email: { type: String, required: true, unique: true, lowercase: true, trim: true, maxlength: 254 },
  phone: { type: String, required: true, trim: true, maxlength: 24 },
  passwordHash: { type: String, required: true, select: false },
  role: { type: String, enum: ['customer', 'seller', 'admin'], default: 'customer', required: true },
  sellerStatus: { type: String, enum: ['not_applicable', 'pending', 'approved', 'blocked'], default: 'not_applicable' },
  shopName: { type: String, trim: true, maxlength: 120, default: '' }
}, { timestamps: true, versionKey: false });

userSchema.index({ role: 1, sellerStatus: 1, createdAt: -1 });
module.exports = mongoose.model('User', userSchema);