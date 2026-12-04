import { PageHeader } from '@/components/layout/PageHeader';
import { AuditLogCard } from './AuditLogCard';
import { OperationsCard } from './OperationsCard';
import { StatusCard } from './StatusCard';

export default function AdminSystemPage() {
  return (
    <div className="space-y-4">
      <PageHeader title="System & audit" description="Health, operations and the record of who changed what." />
      <StatusCard />
      <OperationsCard />
      <AuditLogCard />
    </div>
  );
}
