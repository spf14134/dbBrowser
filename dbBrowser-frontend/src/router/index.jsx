import { createBrowserRouter } from 'react-router-dom';
import AppLayout from '../components/layout/AppLayout';
import Login from '../pages/Login';
import Dashboard from '../pages/Dashboard';
import ConnectionList from '../pages/connections/ConnectionList';
import QueryEditor from '../pages/query/QueryEditor';
import MetadataBrowser from '../pages/metadata/MetadataBrowser';

const router = createBrowserRouter([
  {
    path: '/login',
    element: <Login />,
  },
  {
    path: '/',
    element: <AppLayout />,
    children: [
      { index: true, element: <Dashboard /> },
      { path: 'connections', element: <ConnectionList /> },
      { path: 'query', element: <QueryEditor /> },
      { path: 'query/:connectionId', element: <QueryEditor /> },
      { path: 'metadata', element: <MetadataBrowser /> },
      { path: 'metadata/:connectionId', element: <MetadataBrowser /> },
    ],
  },
]);

export default router;
