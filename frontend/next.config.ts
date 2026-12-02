import type { NextConfig } from 'next';

const apiTarget = process.env.API_BASE_URL ?? 'http://localhost:8095';

const nextConfig: NextConfig = {
  /**
   * Proxy /api to the Spring Boot backend.
   *
   * <p>Not just a development convenience: it keeps the browser on a single origin, which is what
   * lets the backend's `SameSite=Strict` httpOnly session cookie be sent at all. In production a
   * reverse proxy does the same job and API_BASE_URL points this at the JVM.
   */
  async rewrites() {
    return [{ source: '/api/:path*', destination: `${apiTarget}/api/:path*` }];
  },

  // Type errors fail the build. Lint is a separate step (`pnpm lint`).
  typescript: { ignoreBuildErrors: false },
};

export default nextConfig;
