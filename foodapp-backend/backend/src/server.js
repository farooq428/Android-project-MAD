require('dotenv').config();
const { createApp } = require('./app');
const { connectDatabase } = require('./config/database');

async function start() {
  if (process.env.NODE_ENV === 'production' && (!process.env.JWT_SECRET || process.env.JWT_SECRET.length < 32)) {
    throw new Error('Production requires JWT_SECRET with at least 32 characters');
  }
  await connectDatabase();
  const port = Number(process.env.PORT) || 3000;
  const server = createApp().listen(port, () => console.log(`FoodLine API listening on port ${port}`));

  const shutdown = signal => {
    console.log(`${signal} received; shutting down`);
    server.close(() => process.exit(0));
    setTimeout(() => process.exit(1), 10000).unref();
  };
  process.on('SIGINT', () => shutdown('SIGINT'));
  process.on('SIGTERM', () => shutdown('SIGTERM'));
}

start().catch(error => {
  console.error(`FoodLine API failed to start: ${error.message}`);
  process.exitCode = 1;
});