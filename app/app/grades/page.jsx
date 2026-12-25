'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';

export default function GradesRedirect() {
  const router = useRouter();
  useEffect(() => {
    router.replace('/app/profile');
  }, [router]);
  return null;
}
