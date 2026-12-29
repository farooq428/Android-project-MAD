const express = require('express');
const User = require('../models/User');
const { asyncHandler } = require('../utils/async-handler');

const router = express.Router();

router.get('/', asyncHandler(async (req, res) => {
  const sellers = await User.find({ role: 'seller', sellerStatus: 'approved' })
    .select('name shopName phone').sort({ shopName: 1 });
  res.json({
    success: true,
    data: { sellers: sellers.map(seller => ({ id: seller.id, name: seller.name, shopName: seller.shopName, phone: seller.phone })) }
  });
}));

module.exports = router;