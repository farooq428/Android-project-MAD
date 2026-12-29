function notFound(req, res) {
  res.status(404).json({ success: false, message: `Route not found: ${req.method} ${req.path}` });
}

function errorHandler(error, req, res, next) {
  if (res.headersSent) return next(error);

  let status = error.status || 500;
  let message = error.message || 'Internal server error';
  let details = error.details;

  if (error.name === 'ValidationError') {
    status = 400;
    message = 'Request data is invalid';
    details = Object.values(error.errors).map(item => item.message);
  } else if (error.code === 11000) {
    status = 409;
    message = 'An account with this email already exists';
  } else if (error.type === 'entity.too.large') {
    status = 413;
    message = 'Request body is too large';
  }

  if (status >= 500) console.error(error);
  const payload = { success: false, message };
  if (details) payload.details = details;
  if (process.env.NODE_ENV !== 'production' && status >= 500) payload.error = error.message;
  res.status(status).json(payload);
}

module.exports = { notFound, errorHandler };