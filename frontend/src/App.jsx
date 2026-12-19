import { Routes, Route, Navigate } from 'react-router-dom'
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'
import Dashboard from './pages/dashboard/Dashboard'
import BrowseMaterials from './pages/materials/BrowseMaterials'
import AddMaterial from './pages/materials/AddMaterial'
import EditMaterial from './pages/materials/EditMaterial'
import MyListings from './pages/materials/MyListings'
import Orders from './pages/orders/Orders'
import Broadcast from './pages/broadcasts/Broadcast'
import BroadcastMine from './pages/broadcasts/BroadcastMine'
import BroadcastIncoming from './pages/broadcasts/BroadcastIncoming'
import MyProfile from './pages/profile/MyProfile'
import Moderation from './pages/moderation/Moderation'
import Reports from './pages/reports/Reports'
import IssueReports from './pages/reports/IssueReports'
import ProtectedRoute from './components/common/ProtectedRoute'

function App() {
    return (
        <Routes>
            <Route path="/" element={<Navigate to="/dashboard" replace />} />

            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />

            <Route element={<ProtectedRoute />}>
                <Route path="/dashboard" element={<Dashboard />} />
                <Route path="/browse-materials" element={<BrowseMaterials />} />
                <Route path="/add-material" element={<AddMaterial />} />
                <Route path="/my-listings" element={<MyListings />} />
                <Route path="/edit-material/:id" element={<EditMaterial />} />
                <Route path="/orders" element={<Orders />} />
                <Route path="/broadcast" element={<Broadcast />} />
                <Route path="/broadcast/mine" element={<BroadcastMine />} />
                <Route path="/broadcast/incoming" element={<BroadcastIncoming />} />
                <Route path="/profile" element={<MyProfile />} />
                <Route path="/moderation" element={<Moderation />} />
                <Route path="/reports" element={<Reports />} />
                <Route path="/issue-reports" element={<IssueReports />} />
            </Route>

            <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
    )
}

export default App
