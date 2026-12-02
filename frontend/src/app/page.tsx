import { redirect } from 'next/navigation';

/** The root has no screen of its own: proxy.ts sends a signed-out visitor to /login first. */
export default function Home() {
  redirect('/dashboard');
}
