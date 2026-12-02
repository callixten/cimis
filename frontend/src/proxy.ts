import { NextResponse, type NextRequest } from 'next/server';

/**
 * Redirects an unauthenticated visitor to the login page.
 *
 * <p><b>A convenience, not the security boundary.</b> It checks only that a session cookie is
 * present; it cannot verify the signature. Real enforcement is the backend's JwtAuthFilter, which
 * denies by default. This only spares a signed-out user a dashboard that renders and then empties.
 */

/** Must match app.security.cookie.name in the backend. */
const SESSION_COOKIE = 'cimis_token';

const PUBLIC_PATHS = ['/login'];

export default function proxy(request: NextRequest) {
  const { pathname } = request.nextUrl;

  if (PUBLIC_PATHS.some((path) => pathname === path || pathname.startsWith(`${path}/`))) {
    return NextResponse.next();
  }

  if (!request.cookies.get(SESSION_COOKIE)?.value) {
    const loginUrl = new URL('/login', request.url);
    if (pathname !== '/') loginUrl.searchParams.set('next', pathname);
    return NextResponse.redirect(loginUrl);
  }

  return NextResponse.next();
}

export const config = {
  // `/api` is excluded: those requests must reach the backend and get a JSON 401, not a redirect.
  matcher: ['/((?!api|_next/static|_next/image|favicon.ico|.*\\.(?:svg|png|jpg|jpeg|gif|webp)$).*)'],
};
