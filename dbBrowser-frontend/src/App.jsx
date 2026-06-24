import { Routes, Route, Navigate } from 'react-router-dom';
import { Layout, theme } from 'antd';
import AppLayout from './components/layout/AppLayout';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import ConnectionList from './pages/connections/ConnectionList';
import QueryEditor from './pages/query/QueryEditor';
import MetadataBrowser from './pages/metadata/MetadataBrowser';
import { isAuthenticated } from './utils/storage';

function App() {
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  const ProtectedRoute = ({ children }) => {
    if (!isAuthenticated()) {
      return <Navigate to="/login" replace />;
    }
    return children;
  };

  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route
          index
          element={
            <Layout.Content
              style={{
                margin: '24px 16px',
                padding: 24,
                minHeight: 280,
                background: colorBgContainer,
                borderRadius: borderRadiusLG,
              }}
            >
              <Dashboard />
            </Layout.Content>
          }
        />
        <Route
          path="connections"
          element={
            <Layout.Content
              style={{
                margin: '24px 16px',
                padding: 24,
                minHeight: 280,
                background: colorBgContainer,
                borderRadius: borderRadiusLG,
              }}
            >
              <ConnectionList />
            </Layout.Content>
          }
        />
        <Route
          path="query"
          element={
            <Layout.Content
              style={{
                margin: '24px 16px',
                padding: 24,
                minHeight: 280,
                background: colorBgContainer,
                borderRadius: borderRadiusLG,
              }}
            >
              <QueryEditor />
            </Layout.Content>
          }
        />
        <Route
          path="query/:connectionId"
          element={
            <Layout.Content
              style={{
                margin: '24px 16px',
                padding: 24,
                minHeight: 280,
                background: colorBgContainer,
                borderRadius: borderRadiusLG,
              }}
            >
              <QueryEditor />
            </Layout.Content>
          }
        />
        <Route
          path="metadata"
          element={
            <Layout.Content
              style={{
                margin: '24px 16px',
                padding: 24,
                minHeight: 280,
                background: colorBgContainer,
                borderRadius: borderRadiusLG,
              }}
            >
              <MetadataBrowser />
            </Layout.Content>
          }
        />
        <Route
          path="metadata/:connectionId"
          element={
            <Layout.Content
              style={{
                margin: '24px 16px',
                padding: 24,
                minHeight: 280,
                background: colorBgContainer,
                borderRadius: borderRadiusLG,
              }}
            >
              <MetadataBrowser />
            </Layout.Content>
          }
        />
      </Route>
    </Routes>
  );
}

export default App;
