import { RouterProvider } from 'react-router-dom';
import { Agentation } from 'agentation';
import { Providers } from './providers';
import { router } from './routes';

export function App() {
  return (
    <Providers>
      <RouterProvider router={router} />
      {import.meta.env.DEV && <Agentation endpoint="http://localhost:4747" />}
    </Providers>
  );
}
