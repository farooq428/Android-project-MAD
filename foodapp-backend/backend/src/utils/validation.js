const { HttpError } = require('./http-error');

function requireText(value, field, { min = 1, max = 200 } = {}) {
  if (typeof value !== 'string') throw new HttpError(400, `${field} is required`);
  const clean = value.trim();
  if (clean.length < min || clean.length > max) {
    throw new HttpError(400, `${field} must be between ${min} and ${max} characters`);
  }
  return clean;
}

function requireEmail(value) {
  const email = requireText(value, 'Email', { max: 254 }).toLowerCase();
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) throw new HttpError(400, 'Enter a valid email address');
  return email;
}

function requirePhone(value) {
  const phone = requireText(value, 'Phone', { min: 7, max: 24 });
  if (!/^[+\d][\d\s().-]{5,23}$/.test(phone)) throw new HttpError(400, 'Enter a valid phone number');
  return phone;
}

function requirePositiveInteger(value, field, { max = 100000000 } = {}) {
  const number = typeof value === 'string' && value.trim() !== '' ? Number(value) : value;
  if (!Number.isSafeInteger(number) || number <= 0 || number > max) {
    throw new HttpError(400, `${field} must be a positive whole number`);
  }
  return number;
}

function requireObjectId(value, field = 'ID') {
  if (typeof value !== 'string' || !/^[a-f\d]{24}$/i.test(value)) throw new HttpError(400, `${field} is invalid`);
  return value;
}

module.exports = { requireText, requireEmail, requirePhone, requirePositiveInteger, requireObjectId };