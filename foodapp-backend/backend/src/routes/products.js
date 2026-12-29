const express = require('express');
const Product = require('../models/Product');
const User = require('../models/User');
const { authenticate, requireRole, requireApprovedSeller } = require('../middleware/auth');
const { HttpError } = require('../utils/http-error');
const { asyncHandler } = require('../utils/async-handler');
const { requireText, requirePositiveInteger, requireObjectId } = require('../utils/validation');

const router = express.Router();

function formatProduct(product) {
  const seller = product.seller;
  return {
    id: product.id,
    name: product.name,
    description: product.description,
    price: product.price,
    category: product.category,
    sellerId: seller?._id?.toString() || seller?.toString(),
    sellerName: seller?.shopName || seller?.name || '',
    isActive: product.isActive,
    createdAt: product.createdAt,
    updatedAt: product.updatedAt
  };
}

function productFields(body) {
  return {
    name: requireText(body.name, 'Name', { max: 120 }),
    description: requireText(body.description, 'Description', { max: 1000 }),
    price: requirePositiveInteger(body.price, 'Price'),
    category: requireText(body.category, 'Category', { max: 60 })
  };
}

router.get('/', asyncHandler(async (req, res) => {
  const page = Math.max(1, Math.min(10000, Number.parseInt(req.query.page, 10) || 1));
  const limit = Math.max(1, Math.min(50, Number.parseInt(req.query.limit, 10) || 20));
  const filter = { isActive: true };
  const query = typeof req.query.q === 'string' ? req.query.q.trim().slice(0, 100) : '';
  const category = typeof req.query.category === 'string' ? req.query.category.trim().slice(0, 60) : '';
  if (query) filter.$or = [
    { name: { $regex: escapeRegex(query), $options: 'i' } },
    { description: { $regex: escapeRegex(query), $options: 'i' } },
    { category: { $regex: escapeRegex(query), $options: 'i' } }
  ];
  if (category) filter.category = { $regex: `^${escapeRegex(category)}$`, $options: 'i' };

  const [products, total] = await Promise.all([
    Product.find(filter).populate({ path: 'seller', match: { role: 'seller', sellerStatus: 'approved' }, select: 'name shopName' })
      .sort({ createdAt: -1 }).skip((page - 1) * limit).limit(limit),
    Product.countDocuments(filter)
  ]);
  const visible = products.filter(product => product.seller);
  res.json({ success: true, data: { products: visible.map(formatProduct), pagination: { page, limit, total, pages: Math.ceil(total / limit) } } });
}));

router.get('/mine', authenticate, requireRole('seller'), asyncHandler(async (req, res) => {
  const products = await Product.find({ seller: req.user.id }).populate('seller', 'name shopName').sort({ createdAt: -1 });
  res.json({ success: true, data: { products: products.map(formatProduct) } });
}));

router.post('/', authenticate, requireRole('seller'), requireApprovedSeller, asyncHandler(async (req, res) => {
  const product = await Product.create({ ...productFields(req.body), seller: req.user.id });
  await product.populate('seller', 'name shopName');
  res.status(201).json({ success: true, data: { product: formatProduct(product) } });
}));

router.patch('/:id', authenticate, requireRole('seller'), requireApprovedSeller, asyncHandler(async (req, res) => {
  const id = requireObjectId(req.params.id, 'Product ID');
  const product = await Product.findOneAndUpdate(
    { _id: id, seller: req.user.id },
    productFields(req.body),
    { new: true, runValidators: true }
  ).populate('seller', 'name shopName');
  if (!product) throw new HttpError(404, 'Product not found');
  res.json({ success: true, data: { product: formatProduct(product) } });
}));

router.delete('/:id', authenticate, requireRole('seller'), requireApprovedSeller, asyncHandler(async (req, res) => {
  const id = requireObjectId(req.params.id, 'Product ID');
  const product = await Product.findOneAndUpdate({ _id: id, seller: req.user.id }, { isActive: false }, { new: true });
  if (!product) throw new HttpError(404, 'Product not found');
  res.json({ success: true, message: 'Product removed from the menu' });
}));

function escapeRegex(value) {
  return value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

module.exports = router;