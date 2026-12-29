const jwt = require('jsonwebtoken');
const User = require('../models/User');
const { HttpError } = require('../utils/http-error');
const { asyncHandler } = require('../utils/async-handler');

function getJwtSecret() {
  const secret = process.env.JWT_SECRET;
  if (!secret || secret.length < 32) throw new Error('JWT_SECRET must be set to at least 32 characters');
  return secret;
}

const authenticate = asyncHandler(async (req, res, next) => {
  const authorization = req.get('authorization') || '';
  const [scheme, token] = authorization.split(' ');
  if (scheme !== 'Bearer' || !token) throw new HttpError(401, 'Authentication required');

  let claims;
  try {
    claims = jwt.verify(token, getJwtSecret());
  } catch {
    throw new HttpError(401, 'Invalid or expired access token');
  }

  const user = await User.findById(claims.sub);
  if (!user) throw new HttpError(401, 'Account no longer exists');
  if (user.role === 'seller' && user.sellerStatus === 'blocked') {
    throw new HttpError(403, 'This seller account is blocked');
  }
  req.user = user;
  next();
});

function requireRole(...roles) {
  return (req, res, next) => {
    if (!req.user || !roles.includes(req.user.role)) return next(new HttpError(403, 'You do not have permission to do this'));
    next();
  };
}

function requireApprovedSeller(req, res, next) {
  if (req.user?.role !== 'seller') return next(new HttpError(403, 'Seller access required'));
  if (req.user.sellerStatus !== 'approved') return next(new HttpError(403, 'Your seller account is awaiting admin approval'));
  next();
}

module.exports = { authenticate, requireRole, requireApprovedSeller, getJwtSecret };