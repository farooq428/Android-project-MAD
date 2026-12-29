const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const { rateLimit } = require('express-rate-limit');
const authRoutes = require('./routes/auth');
const productRoutes = require('./routes/products');
const sellerRoutes = require('./routes/sellers');
const orderRoutes = require('./routes/orders');
const adminRoutes = require('./routes/admin');
const { notFound, errorHandler } = require('./middleware/error-handler');

function createApp() {
  const app = express();
  const origins = (process.env.CORS_ORIGINS || '*').split(',').map(origin => origin.trim()).filter(Boolean);

  app.disable('x-powered-by');
  app.use(helmet());
  app.use(cors({
    origin(origin, callback) {
      if (!origin || origins.includes('*') || origins.includes(origin)) return callback(null, true);
      return callback(null, false);
    }
  }));
  app.use(express.json({ limit: '100kb' }));

  app.get('/api/health', (req, res) => {
    const mongoose = require('mongoose');
    const ready = mongoose.connection.readyState === 1;
    res.status(ready ? 200 : 503).json({ success: ready, service: 'foodline-api', database: ready ? 'connected' : 'disconnected' });
  });

  app.use('/api/auth', rateLimit({ windowMs: 15 * 60 * 1000, limit: 30, standardHeaders: 'draft-8', legacyHeaders: false }));
  app.use('/api/auth', authRoutes);
  app.use('/api/products', productRoutes);
  app.use('/api/sellers', sellerRoutes);
  app.use('/api/orders', orderRoutes);
  app.use('/api/admin', adminRoutes);
  app.use(notFound);
  app.use(errorHandler);
  return app;
}

module.exports = { createApp };