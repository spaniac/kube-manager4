import { useTranslation } from 'react-i18next';
import { ClusterRegisterForm } from './ClusterRegisterForm';

export function Component() {
  const { t } = useTranslation();

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">{t('cluster.register')}</h1>
      <ClusterRegisterForm />
    </div>
  );
}

Component.displayName = 'ClusterRegisterPage';
