const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const User = require('../models/User');
const { HttpError } = require('../utils/http-error');
const { asyncHandler } = require('../utils/async-handler');
const { requireText, requireEmail, requirePhone } = require('../utils/validation');
const { authenticate, getJwtSecret } = require('../middleware/auth');

const router = express.Router();

function publicUser(user) {
  return {
    id: user.id,
    name: user.name,
    email: user.email,
    phone: user.phone,
    role: user.role,
    sellerStatus: user.sellerStatus,
    shopName: user.shopName
  };
}

function createToken(user) {
  return jwt.sign({ role: user.role }, getJwtSecret(), {
    subject: user.id,
    expiresIn: process.env.JWT_EXPIRES_IN || '7d',
    issuer: 'foodline-api',
    audience: 'foodline-android'
  });
}

router.post('/register', asyncHandler(async (req, res) => {
  const name = requireText(req.body.name, 'Name', { max: 100 });
  const email = requireEmail(req.body.email);
  const phone = requirePhone(req.body.phone);
  const password = requireText(req.body.password, 'Password', { min: 8, max: 72 });
  const role = req.body.role || 'customer';
  if (!['customer', 'seller'].includes(role)) throw new HttpError(400, 'Role must be customer or seller');

  const shopName = role === 'seller'
    ? requireText(req.body.shopName, 'Shop name', { max: 120 })
    : '';

  const user = await User.create({
    name,
    email,
    phone,
    passwordHash: await bcrypt.hash(password, 12),
    role,
    sellerStatus: role === 'seller' ? 'pending' : 'not_applicable',
    shopName
  });

  res.status(201).json({
    success: true,
    message: role === 'seller' ? 'Seller request submitted for admin approval' : 'Account created',
    data: { user: publicUser(user), token: createToken(user) }
  });
}));

router.post('/login', asyncHandler(async (req, res) => {
  const email = requireEmail(req.body.email);
  const password = requireText(req.body.password, 'Password', { max: 72 });
  const user = await User.findOne({ email }).select('+passwordHash');
  if (!user || !(await bcrypt.compare(password, user.passwordHash))) {
    throw new HttpError(401, 'Email or password is incorrect');
  }
  if (user.role === 'seller' && user.sellerStatus === 'blocked') {
    throw new HttpError(403, 'This seller account is blocked');
  }

  res.json({ success: true, data: { user: publicUser(user), token: createToken(user) } });
}));

router.get('/me', authenticate, (req, res) => {
  res.json({ success: true, data: { user: publicUser(req.user) } });
});

module.exports = router;