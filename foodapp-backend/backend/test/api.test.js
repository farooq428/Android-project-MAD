const test = require('node:test');
const assert = require('node:assert/strict');
const request = require('supertest');
const mongoose = require('mongoose');
const { createApp } = require('../src/app');

process.env.JWT_SECRET = process.env.JWT_SECRET || 'test-only-secret-that-is-at-least-32-characters';
const app = createApp();

test('health endpoint reports database readiness', async () => {
  const response = await request(app).get('/api/health');
  assert.equal(response.status, 503);
  assert.equal(response.body.database, 'disconnected');
});

test('register rejects missing fields before trying database access', async () => {
  const response = await request(app).post('/api/auth/register').send({});
  assert.equal(response.status, 400);
  assert.match(response.body.message, /Name is required/);
});

test('public registration cannot create an administrator', async () => {
  const response = await request(app).post('/api/auth/register').send({
    name: 'Test Admin',
    email: 'admin@example.com',
    phone: '+923001234567',
    password: 'secure-password',
    role: 'admin'
  });
  assert.equal(response.status, 400);
  assert.match(response.body.message, /customer or seller/);
});

test('protected route requires a bearer token', async () => {
  const response = await request(app).get('/api/auth/me');
  assert.equal(response.status, 401);
  assert.match(response.body.message, /Authentication required/);
});

test.after(async () => {
  await mongoose.disconnect();
});