const express = require('express');
const Order = require('../models/Order');
const Product = require('../models/Product');
const { authenticate, requireRole, requireApprovedSeller } = require('../middleware/auth');
const { HttpError } = require('../utils/http-error');
const { asyncHandler } = require('../utils/async-handler');
const { requireText, requirePhone, requirePositiveInteger, requireObjectId } = require('../utils/validation');

const router = express.Router();
const STATUS_ORDER = ['Placed', 'Accepted', 'Preparing', 'Ready'];

function formatOrder(order) {
  return {
    id: order.id,
    orderId: order.id,
    customerName: order.customerName,
    customerPhone: order.customerPhone,
    deliveryAddress: order.deliveryAddress,
    items: order.items.map(item => ({
      productId: item.product?.toString?.() || item.product,
      sellerId: item.seller?.toString?.() || item.seller,
      name: item.name,
      price: item.price,
      quantity: item.quantity,
      lineTotal: item.lineTotal
    })),
    totalAmount: order.totalAmount,
    status: order.status,
    orderDate: order.createdAt,
    createdAt: order.createdAt,
    sellerOrders: order.sellerOrders.map(item => ({
      sellerId: item.seller?.toString?.() || item.seller,
      sellerName: item.sellerName,
      status: item.status
    }))
  };
}

router.post('/', authenticate, requireRole('customer'), asyncHandler(async (req, res) => {
  const customerName = requireText(req.body.customerName, 'Customer name', { max: 100 });
  const customerPhone = requirePhone(req.body.customerPhone);
  const deliveryAddress = requireText(req.body.deliveryAddress, 'Delivery address', { max: 500 });
  if (!Array.isArray(req.body.items) || req.body.items.length < 1 || req.body.items.length > 50) {
    throw new HttpError(400, 'Order must contain between 1 and 50 items');
  }

  const requested = new Map();
  for (const item of req.body.items) {
    const productId = requireObjectId(item?.productId, 'Product ID');
    const quantity = requirePositiveInteger(item?.quantity, 'Quantity', { max: 99 });
    const combined = (requested.get(productId) || 0) + quantity;
    if (combined > 99) throw new HttpError(400, 'Combined product quantity cannot exceed 99');
    requested.set(productId, combined);
  }

  const products = await Product.find({ _id: { $in: [...requested.keys()] }, isActive: true })
    .populate({ path: 'seller', select: 'name shopName role sellerStatus' });
  if (products.length !== requested.size || products.some(product =>
    !product.seller || product.seller.role !== 'seller' || product.seller.sellerStatus !== 'approved'
  )) {
    throw new HttpError(400, 'One or more selected food items are no longer available');
  }

  let totalAmount = 0;
  const items = products.map(product => {
    const quantity = requested.get(product.id);
    const lineTotal = product.price * quantity;
    totalAmount += lineTotal;
    return {
      product: product.id,
      seller: product.seller.id,
      name: product.name,
      price: product.price,
      quantity,
      lineTotal
    };
  });
  if (!Number.isSafeInteger(totalAmount)) throw new HttpError(400, 'Order total exceeds the supported limit');

  const sellerMap = new Map();
  for (const item of items) {
    const product = products.find(candidate => candidate.id === item.product);
    sellerMap.set(product.seller.id, product.seller.shopName || product.seller.name);
  }

  const order = await Order.create({
    customer: req.user.id,
    customerName,
    customerPhone,
    deliveryAddress,
    items,
    sellerOrders: [...sellerMap].map(([seller, sellerName]) => ({ seller, sellerName, status: 'Placed' })),
    totalAmount,
    status: 'Placed'
  });
  res.status(201).json({ success: true, data: { order: formatOrder(order) } });
}));

router.get('/mine', authenticate, requireRole('customer'), asyncHandler(async (req, res) => {
  const orders = await Order.find({ customer: req.user.id }).sort({ createdAt: -1 });
  res.json({ success: true, data: { orders: orders.map(formatOrder) } });
}));

router.get('/seller', authenticate, requireRole('seller'), requireApprovedSeller, asyncHandler(async (req, res) => {
  const orders = await Order.find({ 'sellerOrders.seller': req.user.id }).sort({ createdAt: -1 });
  res.json({
    success: true,
    data: {
      orders: orders.map(order => {
        const formatted = formatOrder(order);
        formatted.items = formatted.items.filter(item => item.sellerId === req.user.id);
        formatted.sellerOrders = formatted.sellerOrders.filter(item => item.sellerId === req.user.id);
        return formatted;
      })
    }
  });
}));

router.patch('/:id/status', authenticate, requireRole('seller'), requireApprovedSeller, asyncHandler(async (req, res) => {
  const orderId = requireObjectId(req.params.id, 'Order ID');
  const nextStatus = req.body.status;
  const currentIndex = STATUS_ORDER.indexOf(nextStatus);
  if (currentIndex < 1) throw new HttpError(400, 'Status must be Accepted, Preparing, or Ready');

  const order = await Order.findOne({ _id: orderId, 'sellerOrders.seller': req.user.id });
  if (!order) throw new HttpError(404, 'Order not found');
  const sellerOrder = order.sellerOrders.find(item => item.seller.toString() === req.user.id);
  if (!sellerOrder) throw new HttpError(404, 'Order not found');
  if (STATUS_ORDER.indexOf(sellerOrder.status) + 1 !== currentIndex) {
    throw new HttpError(409, `Order must move one step forward from ${sellerOrder.status}`);
  }

  sellerOrder.status = nextStatus;
  order.status = STATUS_ORDER[Math.min(...order.sellerOrders.map(item => STATUS_ORDER.indexOf(item.status)))];
  await order.save();
  res.json({ success: true, data: { order: formatOrder(order) } });
}));

module.exports = router;