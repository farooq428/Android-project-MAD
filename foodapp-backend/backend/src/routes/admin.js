const express = require('express');
const User = require('../models/User');
const { authenticate, requireRole } = require('../middleware/auth');
const { HttpError } = require('../utils/http-error');
const { asyncHandler } = require('../utils/async-handler');
const { requireObjectId } = require('../utils/validation');

const router = express.Router();
router.use(authenticate, requireRole('admin'));

router.get('/sellers', asyncHandler(async (req, res) => {
  const allowedStatuses = ['pending', 'approved', 'blocked'];
  const filter = { role: 'seller' };
  if (req.query.status !== undefined) {
    if (!allowedStatuses.includes(req.query.status)) throw new HttpError(400, 'Status must be pending, approved, or blocked');
    filter.sellerStatus = req.query.status;
  }
  const sellers = await User.find(filter).select('name email phone shopName sellerStatus createdAt').sort({ createdAt: -1 });
  res.json({ success: true, data: { sellers } });
}));

router.patch('/sellers/:id/status', asyncHandler(async (req, res) => {
  const sellerId = requireObjectId(req.params.id, 'Seller ID');
  const status = req.body.status;
  if (!['approved', 'blocked'].includes(status)) throw new HttpError(400, 'Status must be approved or blocked');
  const seller = await User.findOneAndUpdate(
    { _id: sellerId, role: 'seller' },
    { sellerStatus: status },
    { new: true, runValidators: true }
  ).select('name email phone shopName sellerStatus createdAt');
  if (!seller) throw new HttpError(404, 'Seller account not found');
  res.json({ success: true, message: `Seller ${status}`, data: { seller } });
}));

module.exports = router;