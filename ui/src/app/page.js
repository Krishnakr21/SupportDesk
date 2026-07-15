'use client';

import { useState, useEffect } from 'react';
import axios from 'axios';
import {
  LifeBuoy,
  LayoutDashboard,
  Ticket,
  PlusCircle,
  Users,
  Shield,
  Download,
  LogOut,
  User,
  Clock,
  CheckCircle,
  AlertCircle,
  FolderPlus,
  Send,
  Paperclip,
  Trash2,
  Lock,
  Mail,
  Search,
  ChevronRight,
  Filter,
  FileSpreadsheet,
  Star,
  Activity,
  Edit,
  Check
} from 'lucide-react';

// Axios Instance configuration
const api = axios.create({
  baseURL: '',
});

// Request interceptor to attach JWT token
api.interceptors.request.use((config) => {
  if (typeof window !== 'undefined') {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

export default function Home() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [activeView, setActiveView] = useState('dashboard');
  
  // Auth Form State
  const [authTab, setAuthTab] = useState('login');
  const [authEmail, setAuthEmail] = useState('');
  const [authPassword, setAuthPassword] = useState('');
  const [authFullName, setAuthFullName] = useState('');
  const [authError, setAuthError] = useState('');
  const [authSuccess, setAuthSuccess] = useState('');

  // Dashboard Metrics
  const [metrics, setMetrics] = useState({
    totalTickets: 0,
    openTickets: 0,
    inProgressTickets: 0,
    resolvedTickets: 0,
    closedTickets: 0,
    unassignedTickets: 0,
    myAssignedTickets: 0,
    myCreatedTickets: 0,
  });

  // Category & Priority caches
  const [categories, setCategories] = useState([]);
  const [priorities, setPriorities] = useState([]);
  const [agents, setAgents] = useState([]);

  // Ticket Lists & Filtering
  const [tickets, setTickets] = useState([]);
  const [ticketSearch, setTicketSearch] = useState('');
  const [ticketStatusFilter, setTicketStatusFilter] = useState('');
  const [ticketPriorityFilter, setTicketPriorityFilter] = useState('');
  const [ticketCategoryFilter, setTicketCategoryFilter] = useState('');
  const [ticketStartDate, setTicketStartDate] = useState('');
  const [ticketEndDate, setTicketEndDate] = useState('');
  const [ticketSort, setTicketSort] = useState('createdAt,desc');
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [ticketsLoading, setTicketsLoading] = useState(false);

  // Single Ticket Detail View
  const [selectedTicket, setSelectedTicket] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [commentText, setCommentText] = useState('');
  const [comments, setComments] = useState([]);
  const [attachments, setAttachments] = useState([]);
  const [newAgentDescription, setNewAgentDescription] = useState('');
  const [isEditingAgentDesc, setIsEditingAgentDesc] = useState(false);
  const [ratingValue, setRatingValue] = useState(5);
  const [ratingComment, setRatingComment] = useState('');
  const [isRatingSubmitted, setIsRatingSubmitted] = useState(false);
  const [ratingDetail, setRatingDetail] = useState(null);

  // New Ticket Form State
  const [newTitle, setNewTitle] = useState('');
  const [newDescription, setNewDescription] = useState('');
  const [newCategory, setNewCategory] = useState('');
  const [newPriority, setNewPriority] = useState('');
  const [ticketFormFiles, setTicketFormFiles] = useState([]);
  const [createTicketLoading, setCreateTicketLoading] = useState(false);
  const [createTicketError, setCreateTicketError] = useState('');

  // Admin User Management State
  const [usersList, setUsersList] = useState([]);
  const [createUserTab, setCreateUserTab] = useState('agent');
  const [adminUserEmail, setAdminUserEmail] = useState('');
  const [adminUserPassword, setAdminUserPassword] = useState('');
  const [adminUserFullName, setAdminUserFullName] = useState('');
  const [adminUserSuccess, setAdminUserSuccess] = useState('');
  const [adminUserError, setAdminUserError] = useState('');

  // Admin Categories & Priorities Management State
  const [adminCatName, setAdminCatName] = useState('');
  const [adminCatDesc, setAdminCatDesc] = useState('');
  const [adminPriorityName, setAdminPriorityName] = useState('');
  const [adminPriorityWeight, setAdminPriorityWeight] = useState(1);

  // Toast / Status Message
  const [notification, setNotification] = useState({ show: false, message: '', type: 'info' });

  const showToast = (message, type = 'info') => {
    setNotification({ show: true, message, type });
    setTimeout(() => {
      setNotification((prev) => ({ ...prev, show: false }));
    }, 4000);
  };

  // Check login state on mount
  useEffect(() => {
    const checkLogin = async () => {
      const token = localStorage.getItem('token');
      if (token) {
        try {
          const res = await api.get('/api/user/me');
          setUser(res.data);
          fetchCommonMetadata();
        } catch (e) {
          localStorage.removeItem('token');
          setUser(null);
        }
      }
      setLoading(false);
    };
    checkLogin();
  }, []);

  // Fetch metadata once logged in
  useEffect(() => {
    if (user) {
      fetchDashboardMetrics();
      fetchCommonMetadata();
      loadTickets();
      if (user.role === 'ADMIN') {
        loadUsers();
      }
    }
  }, [user, activeView]);

  const fetchDashboardMetrics = async () => {
    try {
      const res = await api.get('/api/dashboard/summary');
      setMetrics(res.data);
    } catch (e) {
      console.error(e);
    }
  };

  const fetchCommonMetadata = async () => {
    try {
      const [catsRes, priosRes] = await Promise.all([
        api.get('/api/categories'),
        api.get('/api/priorities')
      ]);
      setCategories(catsRes.data);
      setPriorities(priosRes.data);

      if (user?.role === 'ADMIN') {
        const agentsRes = await api.get('/api/admin/user-queries/agents');
        setAgents(agentsRes.data);
      }
    } catch (e) {
      console.error(e);
    }
  };

  // Core Auth operations
  const handleLogin = async (e) => {
    e.preventDefault();
    setAuthError('');
    setAuthSuccess('');
    try {
      const res = await api.post('/api/auth/login', {
        email: authEmail,
        password: authPassword
      });
      localStorage.setItem('token', res.data.token);
      
      // Get detailed user profile
      const userRes = await api.get('/api/user/me');
      setUser(userRes.data);
      showToast('Logged in successfully', 'success');
    } catch (err) {
      setAuthError(err.response?.data?.message || 'Invalid email or password');
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setAuthError('');
    setAuthSuccess('');
    try {
      await api.post('/api/auth/register', {
        fullName: authFullName,
        email: authEmail,
        password: authPassword
      });
      setAuthSuccess('Registration successful! Please login.');
      setAuthTab('login');
      setAuthPassword('');
    } catch (err) {
      setAuthError(err.response?.data?.message || 'Registration failed. Try again.');
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    setUser(null);
    setSelectedTicket(null);
    showToast('Logged out successfully', 'info');
  };

  // Tickets loader
  const loadTickets = async (page = 0) => {
    setTicketsLoading(true);
    try {
      const params = new URLSearchParams({
        page: page.toString(),
        size: '10',
        sort: ticketSort
      });
      if (ticketSearch) params.append('keyword', ticketSearch);
      if (ticketStatusFilter) params.append('status', ticketStatusFilter);
      if (ticketPriorityFilter) params.append('priorityId', ticketPriorityFilter);
      if (ticketCategoryFilter) params.append('categoryId', ticketCategoryFilter);
      if (ticketStartDate) params.append('startDate', ticketStartDate);
      if (ticketEndDate) params.append('endDate', ticketEndDate);

      const res = await api.get(`/api/tickets/search?${params.toString()}`);
      setTickets(res.data.content);
      setTotalPages(res.data.totalPages);
      setCurrentPage(page);
    } catch (e) {
      console.error(e);
      showToast('Failed to load tickets', 'error');
    }
  };

  const handleResetFilters = () => {
    setTicketSearch('');
    setTicketStatusFilter('');
    setTicketPriorityFilter('');
    setTicketCategoryFilter('');
    setTicketStartDate('');
    setTicketEndDate('');
    setTicketSort('createdAt,desc');
    
    // Trigger load with empty states
    const params = new URLSearchParams({
      page: '0',
      size: '10',
      sort: 'createdAt,desc'
    });
    setTicketsLoading(true);
    api.get(`/api/tickets/search?${params.toString()}`)
      .then(res => {
        setTickets(res.data.content);
        setTotalPages(res.data.totalPages);
        setCurrentPage(0);
      })
      .catch(() => showToast('Failed to load tickets', 'error'))
      .finally(() => setTicketsLoading(false));
  };

  const handleTicketClick = async (ticketId) => {
    setDetailLoading(true);
    try {
      const [ticketRes, commentsRes, attachmentsRes] = await Promise.all([
        api.get(`/api/tickets/${ticketId}`),
        api.get(`/api/tickets/${ticketId}/comments`),
        api.get(`/api/tickets/${ticketId}/attachments`)
      ]);
      setSelectedTicket(ticketRes.data);
      setComments(commentsRes.data);
      setAttachments(attachmentsRes.data);
      setNewAgentDescription(ticketRes.data.agentDescription || '');
      setIsEditingAgentDesc(false);
      
      // Reset rating dialog
      setIsRatingSubmitted(false);
      setRatingComment('');
      
      // Load rating if exists
      try {
        const ratingRes = await api.get(`/api/tickets/${ticketId}/rating`);
        setRatingDetail(ratingRes.data);
      } catch (err) {
        setRatingDetail(null);
      }

      setActiveView('ticket-detail');
    } catch (e) {
      console.error(e);
      showToast('Failed to load ticket details', 'error');
    } finally {
      setDetailLoading(false);
    }
  };

  // Submit Comments
  const handleAddComment = async (e) => {
    e.preventDefault();
    if (!commentText.trim()) return;
    try {
      const res = await api.post(`/api/tickets/${selectedTicket.id}/comments`, {
        commentText: commentText
      });
      setComments((prev) => [...prev, res.data]);
      setCommentText('');
      showToast('Comment added', 'success');
      // Refresh ticket detail to pull updated status or changes
      handleTicketClick(selectedTicket.id);
    } catch (e) {
      showToast('Failed to add comment', 'error');
    }
  };

  // File Upload Attachments
  const handleAttachmentUpload = async (e) => {
    const files = e.target.files;
    if (!files || files.length === 0) return;
    const formData = new FormData();
    formData.append('file', files[0]);

    try {
      const res = await api.post(`/api/tickets/${selectedTicket.id}/attachments`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      setAttachments((prev) => [...prev, res.data]);
      showToast('Attachment uploaded successfully', 'success');
      handleTicketClick(selectedTicket.id);
    } catch (e) {
      showToast('Attachment upload failed', 'error');
    }
  };

  const handleDeleteAttachment = async (attachmentId) => {
    if (!confirm('Are you sure you want to delete this attachment?')) return;
    try {
      await api.delete(`/api/tickets/${selectedTicket.id}/attachments/${attachmentId}`);
      setAttachments((prev) => prev.filter(att => att.id !== attachmentId));
      showToast('Attachment deleted', 'info');
      handleTicketClick(selectedTicket.id);
    } catch (e) {
      showToast('Failed to delete attachment', 'error');
    }
  };

  // Status & Assignment Actions
  const handleStatusUpdate = async (status) => {
    try {
      const res = await api.put(`/api/tickets/${selectedTicket.id}/status`, {
        status: status
      });
      setSelectedTicket(res.data);
      showToast(`Ticket status updated to ${status}`, 'success');
      handleTicketClick(selectedTicket.id);
    } catch (e) {
      showToast(e.response?.data?.message || 'Workflow rule violation', 'error');
    }
  };

  const handleAgentAssignment = async (agentId) => {
    try {
      const res = await api.put(`/api/admin/tickets/${selectedTicket.id}/assign`, {
        agentId: parseInt(agentId)
      });
      setSelectedTicket(res.data);
      showToast('Ticket assigned successfully', 'success');
      handleTicketClick(selectedTicket.id);
    } catch (e) {
      showToast('Assignment failed', 'error');
    }
  };

  const handlePriorityUpdate = async (prioId) => {
    try {
      const res = await api.put(`/api/tickets/${selectedTicket.id}`, {
        title: selectedTicket.title,
        description: selectedTicket.description,
        categoryId: selectedTicket.category.id,
        priorityId: parseInt(prioId)
      });
      setSelectedTicket(res.data);
      showToast('Priority updated', 'success');
    } catch (e) {
      showToast('Priority update failed', 'error');
    }
  };

  const handleCategoryUpdate = async (catId) => {
    try {
      const res = await api.put(`/api/tickets/${selectedTicket.id}`, {
        title: selectedTicket.title,
        description: selectedTicket.description,
        categoryId: parseInt(catId),
        priorityId: selectedTicket.priority.id
      });
      setSelectedTicket(res.data);
      showToast('Category updated', 'success');
    } catch (e) {
      showToast('Category update failed', 'error');
    }
  };

  // Agent internal note update
  const handleAgentDescriptionUpdate = async () => {
    try {
      const res = await api.put(`/api/agent/tickets/${selectedTicket.id}/description`, {
        description: newAgentDescription
      });
      setSelectedTicket(res.data);
      setIsEditingAgentDesc(false);
      showToast('Internal note updated', 'success');
    } catch (e) {
      showToast('Failed to update note', 'error');
    }
  };

  // Submit Ticket Rating (Customer)
  const handleSubmitRating = async (e) => {
    e.preventDefault();
    try {
      const res = await api.post(`/api/tickets/${selectedTicket.id}/rating`, {
        rating: ratingValue,
        comment: ratingComment
      });
      setRatingDetail(res.data);
      setIsRatingSubmitted(true);
      showToast('Thank you for rating!', 'success');
    } catch (e) {
      showToast('Failed to submit rating', 'error');
    }
  };

  // Create Ticket Form Action
  const handleCreateTicket = async (e) => {
    e.preventDefault();
    setCreateTicketError('');
    if (!newCategory || !newPriority) {
      setCreateTicketError('Please select category and priority');
      return;
    }
    setCreateTicketLoading(true);
    try {
      const res = await api.post('/api/tickets', {
        title: newTitle,
        description: newDescription,
        categoryId: parseInt(newCategory),
        priorityId: parseInt(newPriority)
      });

      // Handle any initial file attachments
      if (ticketFormFiles.length > 0) {
        const formData = new FormData();
        formData.append('file', ticketFormFiles[0]);
        await api.post(`/api/tickets/${res.data.id}/attachments`, formData, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });
      }

      setNewTitle('');
      setNewDescription('');
      setNewCategory('');
      setNewPriority('');
      setTicketFormFiles([]);
      showToast('Ticket created successfully', 'success');
      setActiveView('tickets');
    } catch (err) {
      setCreateTicketError(err.response?.data?.message || 'Failed to submit ticket');
    } finally {
      setCreateTicketLoading(false);
    }
  };

  // Admin User CRUD
  const loadUsers = async () => {
    try {
      const res = await api.get('/api/admin/users');
      setUsersList(res.data);
    } catch (e) {
      console.error(e);
    }
  };

  const handleToggleUserActive = async (userObj) => {
    try {
      if (userObj.status === 'ACTIVE') {
        await api.patch(`/api/admin/users/${userObj.id}/deactivate`);
        showToast('User deactivated', 'info');
      } else {
        await api.patch(`/api/admin/users/${userObj.id}/activate`);
        showToast('User activated', 'success');
      }
      loadUsers();
    } catch (e) {
      showToast('Failed to update user status', 'error');
    }
  };

  const handleAdminCreateUser = async (e) => {
    e.preventDefault();
    setAdminUserError('');
    setAdminUserSuccess('');
    try {
      const endpoint = createUserTab === 'agent' ? '/api/admin/users/create-agent' : '/api/admin/users/create-customer';
      await api.post(endpoint, {
        fullName: adminUserFullName,
        email: adminUserEmail,
        password: adminUserPassword
      });
      setAdminUserSuccess(`New ${createUserTab} created successfully!`);
      setAdminUserEmail('');
      setAdminUserPassword('');
      setAdminUserFullName('');
      loadUsers();
    } catch (err) {
      setAdminUserError(err.response?.data?.message || 'Creation failed');
    }
  };

  // Admin Categories & Priorities CRUD
  const handleCreateCategory = async (e) => {
    e.preventDefault();
    if (!adminCatName.trim()) return;
    try {
      await api.post('/api/admin/categories/create', {
        name: adminCatName,
        description: adminCatDesc
      });
      setAdminCatName('');
      setAdminCatDesc('');
      showToast('Category created successfully', 'success');
      fetchCommonMetadata();
    } catch (e) {
      showToast('Failed to create category', 'error');
    }
  };

  const handleCreatePriority = async (e) => {
    e.preventDefault();
    if (!adminPriorityName.trim()) return;
    try {
      await api.post('/api/admin/priorities/create', {
        name: adminPriorityName,
        slaHours: parseInt(adminPriorityWeight)
      });
      setAdminPriorityName('');
      setAdminPriorityWeight(1);
      showToast('Priority created successfully', 'success');
      fetchCommonMetadata();
    } catch (e) {
      showToast('Failed to create priority', 'error');
    }
  };

  // Export spreadsheet report
  const handleExportReport = async () => {
    try {
      const res = await api.get('/api/admin/reports/tickets', {
        responseType: 'blob'
      });
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `support_tickets_report_${new Date().toISOString().split('T')[0]}.csv`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      showToast('Report downloaded successfully', 'success');
    } catch (e) {
      showToast('Failed to download report', 'error');
    }
  };

  if (loading) {
    return (
      <div className="flex h-screen items-center justify-center bg-slate-950">
        <div className="flex flex-col items-center space-y-4">
          <LifeBuoy className="h-12 w-12 animate-spin text-indigo-500" />
          <p className="text-slate-400 font-medium">Priming SupportDesk Pro...</p>
        </div>
      </div>
    );
  }

  // RENDER AUTH SCREEN IF UNLOGGED
  if (!user) {
    return (
      <div className="flex min-h-screen items-center justify-center px-4 py-12 sm:px-6 lg:px-8">
        <div className="w-full max-w-md space-y-8 glass-panel p-8">
          <div className="text-center">
            <div className="inline-flex h-16 w-16 items-center justify-center rounded-2xl bg-indigo-500/10 text-indigo-400 mb-4">
              <LifeBuoy className="h-10 w-10 text-indigo-400 animate-pulse" />
            </div>
            <h2 className="text-3xl font-extrabold tracking-tight text-white">
              SupportDesk Pro
            </h2>
            <p className="mt-2 text-sm text-slate-400">
              Customer Support Ticketing System
            </p>
          </div>

          {/* Auth Tab Selector */}
          <div className="grid grid-cols-2 gap-2 p-1 bg-slate-900/60 rounded-xl">
            <button
              onClick={() => { setAuthTab('login'); setAuthError(''); }}
              className={`py-2 text-sm font-semibold rounded-lg transition-all ${
                authTab === 'login'
                  ? 'bg-gradient-to-r from-indigo-600 to-indigo-700 text-white shadow-md'
                  : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              Sign In
            </button>
            <button
              onClick={() => { setAuthTab('register'); setAuthError(''); }}
              className={`py-2 text-sm font-semibold rounded-lg transition-all ${
                authTab === 'register'
                  ? 'bg-gradient-to-r from-indigo-600 to-indigo-700 text-white shadow-md'
                  : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              Register
            </button>
          </div>

          {authError && (
            <div className="flex items-center space-x-2 text-sm text-red-400 bg-red-500/10 border border-red-500/20 p-3 rounded-lg">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{authError}</span>
            </div>
          )}

          {authSuccess && (
            <div className="flex items-center space-x-2 text-sm text-emerald-400 bg-emerald-500/10 border border-emerald-500/20 p-3 rounded-lg">
              <CheckCircle className="h-4 w-4 shrink-0" />
              <span>{authSuccess}</span>
            </div>
          )}

          <form className="mt-8 space-y-6" onSubmit={authTab === 'login' ? handleLogin : handleRegister}>
            {authTab === 'register' && (
              <div>
                <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">Full Name</label>
                <div className="relative">
                  <User className="absolute left-3 top-3.5 h-4 w-4 text-slate-500" />
                  <input
                    type="text"
                    required
                    value={authFullName}
                    onChange={(e) => setAuthFullName(e.target.value)}
                    className="input-field pl-10 input-with-icon"
                    style={{ paddingLeft: '2.75rem' }}
                    placeholder="John Doe"
                  />
                </div>
              </div>
            )}

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">Email Address</label>
              <div className="relative">
                <Mail className="absolute left-3 top-3.5 h-4 w-4 text-slate-500" />
                <input
                  type="email"
                  required
                  value={authEmail}
                  onChange={(e) => setAuthEmail(e.target.value)}
                  className="input-field pl-10 input-with-icon"
                  style={{ paddingLeft: '2.75rem' }}
                  placeholder="name@example.com"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">Password</label>
              <div className="relative">
                <Lock className="absolute left-3 top-3.5 h-4 w-4 text-slate-500" />
                <input
                  type="password"
                  required
                  value={authPassword}
                  onChange={(e) => setAuthPassword(e.target.value)}
                  className="input-field pl-10 input-with-icon"
                  style={{ paddingLeft: '2.75rem' }}
                  placeholder="••••••••"
                />
              </div>
            </div>

            <button type="submit" className="w-full btn-primary py-3">
              {authTab === 'login' ? 'Access Portal' : 'Create Customer Account'}
            </button>
          </form>
        </div>
      </div>
    );
  }

  // MAIN AUTHENTICATED WORKSPACE
  return (
    <div className="flex h-screen overflow-hidden bg-slate-950">
      
      {/* Toast Notification */}
      {notification.show && (
        <div className={`fixed bottom-4 right-4 z-50 flex items-center space-x-3 px-4 py-3 rounded-xl shadow-2xl transition-all duration-300 border ${
          notification.type === 'success' 
            ? 'bg-emerald-500/10 border-emerald-500/20 text-emerald-300' 
            : notification.type === 'error'
            ? 'bg-red-500/10 border-red-500/20 text-red-300'
            : 'bg-indigo-500/10 border-indigo-500/20 text-indigo-300'
        }`}>
          {notification.type === 'success' && <CheckCircle className="h-5 w-5" />}
          {notification.type === 'error' && <AlertCircle className="h-5 w-5" />}
          {notification.type === 'info' && <LifeBuoy className="h-5 w-5 animate-pulse" />}
          <span className="font-semibold text-sm">{notification.message}</span>
        </div>
      )}

      {/* SIDEBAR PANEL */}
      <aside className="w-64 border-r border-slate-900 bg-slate-950/80 flex flex-col justify-between p-6">
        <div className="space-y-8">
          
          {/* Brand Header */}
          <div className="flex items-center space-x-3">
            <div className="h-10 w-10 flex items-center justify-center rounded-xl bg-gradient-to-tr from-indigo-500 to-purple-600 text-white shadow-lg">
              <LifeBuoy className="h-6 w-6" />
            </div>
            <div>
              <h1 className="font-bold text-white tracking-tight">SupportDesk</h1>
              <p className="text-xs text-indigo-400 font-semibold tracking-wider uppercase">PRO EDITION</p>
            </div>
          </div>

          {/* Navigation Links based on role */}
          <nav className="space-y-1">
            <button
              onClick={() => setActiveView('dashboard')}
              className={`w-full flex items-center space-x-3 px-3 py-2.5 rounded-lg text-sm font-semibold transition-all ${
                activeView === 'dashboard'
                  ? 'bg-indigo-500/10 text-indigo-400'
                  : 'text-slate-400 hover:bg-slate-900/60 hover:text-slate-200'
              }`}
            >
              <LayoutDashboard className="h-4 w-4" />
              <span>Dashboard</span>
            </button>

            <button
              onClick={() => setActiveView('tickets')}
              className={`w-full flex items-center space-x-3 px-3 py-2.5 rounded-lg text-sm font-semibold transition-all ${
                activeView === 'tickets' || activeView === 'ticket-detail'
                  ? 'bg-indigo-500/10 text-indigo-400'
                  : 'text-slate-400 hover:bg-slate-900/60 hover:text-slate-200'
              }`}
            >
              <Ticket className="h-4 w-4" />
              <span>
                {user.role === 'CUSTOMER' ? 'My Tickets' : user.role === 'AGENT' ? 'Assigned Tickets' : 'All Tickets'}
              </span>
            </button>

            {user.role === 'CUSTOMER' && (
              <button
                onClick={() => setActiveView('create-ticket')}
                className={`w-full flex items-center space-x-3 px-3 py-2.5 rounded-lg text-sm font-semibold transition-all ${
                  activeView === 'create-ticket'
                    ? 'bg-indigo-500/10 text-indigo-400'
                    : 'text-slate-400 hover:bg-slate-900/60 hover:text-slate-200'
                }`}
              >
                <PlusCircle className="h-4 w-4" />
                <span>Submit Ticket</span>
              </button>
            )}

            {user.role === 'ADMIN' && (
              <>
                <div className="pt-4 pb-2">
                  <p className="text-[10px] font-bold tracking-widest text-slate-500 uppercase px-3">System Administration</p>
                </div>

                <button
                  onClick={() => setActiveView('users')}
                  className={`w-full flex items-center space-x-3 px-3 py-2.5 rounded-lg text-sm font-semibold transition-all ${
                    activeView === 'users'
                      ? 'bg-indigo-500/10 text-indigo-400'
                      : 'text-slate-400 hover:bg-slate-900/60 hover:text-slate-200'
                  }`}
                >
                  <Users className="h-4 w-4" />
                  <span>Manage Users</span>
                </button>

                <button
                  onClick={() => setActiveView('categories')}
                  className={`w-full flex items-center space-x-3 px-3 py-2.5 rounded-lg text-sm font-semibold transition-all ${
                    activeView === 'categories'
                      ? 'bg-indigo-500/10 text-indigo-400'
                      : 'text-slate-400 hover:bg-slate-900/60 hover:text-slate-200'
                  }`}
                >
                  <FolderPlus className="h-4 w-4" />
                  <span>Categories</span>
                </button>

                <button
                  onClick={() => setActiveView('priorities')}
                  className={`w-full flex items-center space-x-3 px-3 py-2.5 rounded-lg text-sm font-semibold transition-all ${
                    activeView === 'priorities'
                      ? 'bg-indigo-500/10 text-indigo-400'
                      : 'text-slate-400 hover:bg-slate-900/60 hover:text-slate-200'
                  }`}
                >
                  <Shield className="h-4 w-4" />
                  <span>Priorities</span>
                </button>

                <button
                  onClick={() => setActiveView('reports')}
                  className={`w-full flex items-center space-x-3 px-3 py-2.5 rounded-lg text-sm font-semibold transition-all ${
                    activeView === 'reports'
                      ? 'bg-indigo-500/10 text-indigo-400'
                      : 'text-slate-400 hover:bg-slate-900/60 hover:text-slate-200'
                  }`}
                >
                  <FileSpreadsheet className="h-4 w-4" />
                  <span>Data Reports</span>
                </button>
              </>
            )}
          </nav>
        </div>

        {/* User Card Profile Panel */}
        <div className="glass-panel p-4 flex flex-col space-y-3">
          <div className="flex items-center space-x-3">
            <div className="h-9 w-9 flex items-center justify-center rounded-lg bg-indigo-500/10 text-indigo-400">
              <User className="h-5 w-5" />
            </div>
            <div className="overflow-hidden">
              <p className="text-sm font-bold text-white truncate">{user.fullName}</p>
              <span className={`inline-flex px-1.5 py-0.5 rounded text-[10px] font-bold uppercase tracking-wider ${
                user.role === 'ADMIN' ? 'bg-red-500/20 text-red-400' : user.role === 'AGENT' ? 'bg-indigo-500/20 text-indigo-400' : 'bg-emerald-500/20 text-emerald-400'
              }`}>
                {user.role}
              </span>
            </div>
          </div>
          <button
            onClick={handleLogout}
            className="w-full flex items-center justify-center space-x-2 py-2 text-xs font-semibold rounded-lg bg-slate-900 hover:bg-slate-800 text-slate-300 border border-slate-800/80 transition-all"
          >
            <LogOut className="h-3.5 w-3.5" />
            <span>Sign Out</span>
          </button>
        </div>
      </aside>

      {/* MAIN LAYOUT CANVAS */}
      <main className="flex-1 flex flex-col overflow-hidden">
        
        {/* VIEW SCROLLER CANVAS */}
        <div className="flex-1 overflow-y-auto p-8 space-y-8">
          
          {/* VIEW: DASHBOARD */}
          {activeView === 'dashboard' && (
            <div className="space-y-8">
              <div>
                <h2 className="text-3xl font-extrabold text-white tracking-tight">System Metrics Dashboard</h2>
                <p className="text-slate-400 text-sm mt-1">Unified analytics summary for support desk throughput.</p>
              </div>

              {/* Metrics Summary Cards */}
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                <div className="glass-panel p-6 flex items-center justify-between">
                  <div>
                    <p className="text-slate-400 text-xs font-bold uppercase tracking-wider">Total Active Tickets</p>
                    <h3 className="text-3xl font-black text-white mt-2">{metrics.totalTickets}</h3>
                  </div>
                  <div className="h-12 w-12 rounded-xl bg-indigo-500/10 flex items-center justify-center text-indigo-400">
                    <Ticket className="h-6 w-6" />
                  </div>
                </div>

                <div className="glass-panel p-6 flex items-center justify-between">
                  <div>
                    <p className="text-slate-400 text-xs font-bold uppercase tracking-wider">Open / Unresolved</p>
                    <h3 className="text-3xl font-black text-amber-400 mt-2">{metrics.openTickets + metrics.inProgressTickets}</h3>
                  </div>
                  <div className="h-12 w-12 rounded-xl bg-amber-500/10 flex items-center justify-center text-amber-400">
                    <Clock className="h-6 w-6" />
                  </div>
                </div>

                <div className="glass-panel p-6 flex items-center justify-between">
                  <div>
                    <p className="text-slate-400 text-xs font-bold uppercase tracking-wider">Resolved Tickets</p>
                    <h3 className="text-3xl font-black text-emerald-400 mt-2">{metrics.resolvedTickets}</h3>
                  </div>
                  <div className="h-12 w-12 rounded-xl bg-emerald-500/10 flex items-center justify-center text-emerald-400">
                    <CheckCircle className="h-6 w-6" />
                  </div>
                </div>

                <div className="glass-panel p-6 flex items-center justify-between">
                  <div>
                    <p className="text-slate-400 text-xs font-bold uppercase tracking-wider">Closed Tickets</p>
                    <h3 className="text-3xl font-black text-slate-400 mt-2">{metrics.closedTickets}</h3>
                  </div>
                  <div className="h-12 w-12 rounded-xl bg-slate-500/10 flex items-center justify-center text-slate-400">
                    <Check className="h-6 w-6" />
                  </div>
                </div>
              </div>

              {/* Role specific analytics block */}
              <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                <div className="lg:col-span-2 glass-panel p-6 space-y-4">
                  <h4 className="font-extrabold text-white text-lg flex items-center space-x-2">
                    <Activity className="h-5 w-5 text-indigo-400" />
                    <span>Workflow Overview</span>
                  </h4>
                  <div className="grid grid-cols-3 gap-4 text-center">
                    <div className="bg-slate-900/60 p-4 rounded-xl border border-slate-900">
                      <p className="text-xs text-slate-400 font-semibold uppercase">Open</p>
                      <h5 className="text-2xl font-bold text-white mt-1">{metrics.openTickets}</h5>
                    </div>
                    <div className="bg-slate-900/60 p-4 rounded-xl border border-slate-900">
                      <p className="text-xs text-slate-400 font-semibold uppercase">In Progress</p>
                      <h5 className="text-2xl font-bold text-white mt-1">{metrics.inProgressTickets}</h5>
                    </div>
                    <div className="bg-slate-900/60 p-4 rounded-xl border border-slate-900">
                      <p className="text-xs text-slate-400 font-semibold uppercase">Unassigned</p>
                      <h5 className="text-2xl font-bold text-white mt-1">{metrics.unassignedTickets}</h5>
                    </div>
                  </div>
                </div>

                <div className="glass-panel p-6 flex flex-col justify-between">
                  <h4 className="font-extrabold text-white text-lg">My Statistics</h4>
                  <div className="mt-4">
                    {user.role === 'CUSTOMER' && (
                      <div>
                        <p className="text-sm text-slate-400">Submitted Tickets</p>
                        <h5 className="text-4xl font-black text-indigo-400 mt-1">{metrics.myCreatedTickets}</h5>
                      </div>
                    )}
                    {user.role === 'AGENT' && (
                      <div>
                        <p className="text-sm text-slate-400">Assigned Workload</p>
                        <h5 className="text-4xl font-black text-indigo-400 mt-1">{metrics.myAssignedTickets}</h5>
                      </div>
                    )}
                    {user.role === 'ADMIN' && (
                      <div className="space-y-2">
                        <div className="flex justify-between text-sm">
                          <span className="text-slate-400">Active Agents:</span>
                          <span className="text-white font-bold">{agents.length}</span>
                        </div>
                        <div className="flex justify-between text-sm">
                          <span className="text-slate-400">Registered Users:</span>
                          <span className="text-white font-bold">{usersList.length}</span>
                        </div>
                      </div>
                    )}
                  </div>
                  <button 
                    onClick={() => setActiveView('tickets')}
                    className="mt-6 w-full flex items-center justify-center space-x-2 py-2 bg-slate-900 hover:bg-slate-800 text-slate-300 rounded-lg text-xs font-semibold border border-slate-800 transition-all"
                  >
                    <span>View All Records</span>
                    <ChevronRight className="h-3.5 w-3.5" />
                  </button>
                </div>
              </div>
            </div>
          )}

          {/* VIEW: TICKETS LIST */}
          {activeView === 'tickets' && (
            <div className="space-y-8">
              <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
                <div>
                  <h2 className="text-3xl font-extrabold text-white tracking-tight">Support Tickets</h2>
                  <p className="text-slate-400 text-sm mt-1">Browse, filter, and track support cases.</p>
                </div>
                {user.role === 'CUSTOMER' && (
                  <button
                    onClick={() => setActiveView('create-ticket')}
                    className="btn-primary flex items-center space-x-2"
                  >
                    <PlusCircle className="h-4 w-4" />
                    <span>Create Ticket</span>
                  </button>
                )}
              </div>

              {/* SEARCH & FILTER CONTROLS */}
              <div className="glass-panel p-6 space-y-4">
                <div className="grid grid-cols-1 md:grid-cols-4 gap-4 items-center">
                  <div className="relative md:col-span-2">
                    <Search className="absolute left-3 top-3.5 h-4 w-4 text-slate-500" />
                    <input
                      type="text"
                      value={ticketSearch}
                      onChange={(e) => setTicketSearch(e.target.value)}
                      onKeyDown={(e) => e.key === 'Enter' && loadTickets(0)}
                      placeholder="Search title / description..."
                      className="input-field pl-10 input-with-icon"
                      style={{ paddingLeft: '2.75rem' }}
                    />
                  </div>

                  <div className="relative">
                    <select
                      value={ticketCategoryFilter}
                      onChange={(e) => setTicketCategoryFilter(e.target.value)}
                      className="input-field cursor-pointer"
                    >
                      <option value="">All Categories</option>
                      {categories.map((c) => (
                        <option key={c.id} value={c.id}>{c.name}</option>
                      ))}
                    </select>
                  </div>

                  <div className="relative">
                    <select
                      value={ticketPriorityFilter}
                      onChange={(e) => setTicketPriorityFilter(e.target.value)}
                      className="input-field cursor-pointer"
                    >
                      <option value="">All Priorities</option>
                      {priorities.map((p) => (
                        <option key={p.id} value={p.id}>{p.name}</option>
                      ))}
                    </select>
                  </div>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-4 gap-4 items-center">
                  <div>
                    <label className="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1">From Date</label>
                    <input
                      type="date"
                      value={ticketStartDate}
                      onChange={(e) => setTicketStartDate(e.target.value)}
                      className="input-field py-2 text-xs"
                    />
                  </div>

                  <div>
                    <label className="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1">To Date</label>
                    <input
                      type="date"
                      value={ticketEndDate}
                      onChange={(e) => setTicketEndDate(e.target.value)}
                      className="input-field py-2 text-xs"
                    />
                  </div>

                  <div>
                    <label className="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1">Status</label>
                    <select
                      value={ticketStatusFilter}
                      onChange={(e) => setTicketStatusFilter(e.target.value)}
                      className="input-field py-2 text-xs cursor-pointer animate-none"
                    >
                      <option value="">All Statuses</option>
                      <option value="OPEN">Open</option>
                      <option value="IN_PROGRESS">In Progress</option>
                      <option value="RESOLVED">Resolved</option>
                      <option value="CLOSED">Closed</option>
                    </select>
                  </div>

                  <div>
                    <label className="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1">Sort By</label>
                    <select
                      value={ticketSort}
                      onChange={(e) => setTicketSort(e.target.value)}
                      className="input-field py-2 text-xs cursor-pointer"
                    >
                      <option value="createdAt,desc">Newest first</option>
                      <option value="createdAt,asc">Oldest first</option>
                      <option value="priority.slaHours,asc">Highest Priority</option>
                      <option value="priority.slaHours,desc">Lowest Priority</option>
                    </select>
                  </div>
                </div>

                <div className="flex justify-end space-x-2 pt-2">
                  <button
                    onClick={handleResetFilters}
                    className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-slate-300 border border-slate-800 rounded-lg text-xs font-bold transition-all"
                  >
                    Reset Filters
                  </button>
                  <button
                    onClick={() => loadTickets(0)}
                    className="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-xs font-bold transition-all shadow-md shadow-indigo-600/10"
                  >
                    Apply Filters
                  </button>
                </div>
              </div>

              {/* TICKETS TABLE RENDER */}
              <div className="glass-panel overflow-hidden border border-slate-900">
                {ticketsLoading ? (
                  <div className="flex py-20 items-center justify-center">
                    <LifeBuoy className="h-8 w-8 animate-spin text-indigo-500" />
                  </div>
                ) : tickets.length === 0 ? (
                  <div className="flex flex-col py-20 items-center justify-center text-slate-500 space-y-2">
                    <Ticket className="h-10 w-10 text-slate-600" />
                    <p className="font-semibold text-sm">No tickets found matching options.</p>
                  </div>
                ) : (
                  <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="bg-slate-900/60 border-b border-slate-900 text-slate-400 text-xs font-bold uppercase tracking-wider">
                          <th className="p-4">Ticket ID</th>
                          <th className="p-4">Case Title</th>
                          <th className="p-4">Category</th>
                          <th className="p-4">Priority</th>
                          <th className="p-4">Status</th>
                          <th className="p-4">Assigned Agent</th>
                          <th className="p-4">Created Date</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-900 text-sm">
                        {tickets.map((t) => (
                          <tr 
                            key={t.id} 
                            onClick={() => handleTicketClick(t.id)}
                            className="hover:bg-slate-900/30 cursor-pointer transition-all"
                          >
                            <td className="p-4 font-mono font-bold text-indigo-400">#00{t.id}</td>
                            <td className="p-4 font-semibold text-white">{t.title}</td>
                            <td className="p-4 text-slate-300">{t.category?.name}</td>
                            <td className="p-4">
                              <span className={`inline-flex px-2 py-0.5 rounded-full text-xs font-semibold ${
                                t.priority?.name === 'URGENT' ? 'bg-red-500/20 text-red-400 border border-red-500/30' :
                                t.priority?.name === 'HIGH' ? 'bg-orange-500/20 text-orange-400 border border-orange-500/30' :
                                t.priority?.name === 'MEDIUM' ? 'bg-amber-500/20 text-amber-400 border border-amber-500/30' :
                                'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                              }`}>
                                {t.priority?.name}
                              </span>
                            </td>
                            <td className="p-4">
                              <span className={`inline-flex px-2 py-0.5 rounded-full text-xs font-semibold ${
                                t.status === 'RESOLVED' ? 'bg-purple-500/20 text-purple-400 border border-purple-500/30' :
                                t.status === 'IN_PROGRESS' ? 'bg-sky-500/20 text-sky-400 border border-sky-500/30' :
                                t.status === 'CLOSED' ? 'bg-slate-500/20 text-slate-400 border border-slate-500/30' :
                                'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                              }`}>
                                {t.status}
                              </span>
                            </td>
                            <td className="p-4 text-slate-300">
                              {t.agent?.fullName || <span className="text-slate-600 italic">Unassigned</span>}
                            </td>
                            <td className="p-4 text-slate-400 text-xs">
                              {new Date(t.createdAt).toLocaleDateString()}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>

              {/* PAGINATION */}
              {totalPages > 1 && (
                <div className="flex justify-center space-x-2">
                  {Array.from({ length: totalPages }).map((_, idx) => (
                    <button
                      key={idx}
                      onClick={() => loadTickets(idx)}
                      className={`px-3 py-1.5 rounded-lg text-xs font-bold transition-all ${
                        currentPage === idx
                          ? 'bg-indigo-600 text-white shadow-md'
                          : 'bg-slate-900 text-slate-400 hover:text-slate-200'
                      }`}
                    >
                      {idx + 1}
                    </button>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* VIEW: CREATE TICKET (CUSTOMER) */}
          {activeView === 'create-ticket' && (
            <div className="max-w-3xl mx-auto space-y-8">
              <div>
                <h2 className="text-3xl font-extrabold text-white tracking-tight">Submit New Ticket</h2>
                <p className="text-slate-400 text-sm mt-1">Explain the problem clearly, and we will get back to you shortly.</p>
              </div>

              {createTicketError && (
                <div className="flex items-center space-x-2 text-sm text-red-400 bg-red-500/10 border border-red-500/20 p-3 rounded-lg">
                  <AlertCircle className="h-4 w-4" />
                  <span>{createTicketError}</span>
                </div>
              )}

              <form onSubmit={handleCreateTicket} className="glass-panel p-8 space-y-6">
                <div>
                  <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-2">Subject / Title</label>
                  <input
                    type="text"
                    required
                    value={newTitle}
                    onChange={(e) => setNewTitle(e.target.value)}
                    className="input-field"
                    placeholder="Brief summary of the issue..."
                  />
                </div>

                <div>
                  <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-2">Detailed Description</label>
                  <textarea
                    required
                    rows={6}
                    value={newDescription}
                    onChange={(e) => setNewDescription(e.target.value)}
                    className="input-field"
                    placeholder="Provide troubleshooting steps, error logs, or symptoms..."
                  />
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div>
                    <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-2">Category</label>
                    <select
                      required
                      value={newCategory}
                      onChange={(e) => setNewCategory(e.target.value)}
                      className="input-field cursor-pointer"
                    >
                      <option value="">-- Select Category --</option>
                      {categories.map((c) => (
                        <option key={c.id} value={c.id}>{c.name}</option>
                      ))}
                    </select>
                  </div>

                  <div>
                    <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-2">Priority</label>
                    <select
                      required
                      value={newPriority}
                      onChange={(e) => setNewPriority(e.target.value)}
                      className="input-field cursor-pointer"
                    >
                      <option value="">-- Select Priority --</option>
                      {priorities.map((p) => (
                        <option key={p.id} value={p.id}>{p.name}</option>
                      ))}
                    </select>
                  </div>
                </div>

                {/* Attachment Selector */}
                <div>
                  <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-2">Initial Attachment (Optional)</label>
                  <input
                    type="file"
                    onChange={(e) => setTicketFormFiles(e.target.files)}
                    className="input-field py-2 text-sm"
                  />
                </div>

                <button
                  type="submit"
                  disabled={createTicketLoading}
                  className="w-full btn-primary py-3 flex items-center justify-center space-x-2"
                >
                  {createTicketLoading ? (
                    <LifeBuoy className="h-5 w-5 animate-spin text-white" />
                  ) : (
                    <>
                      <PlusCircle className="h-5 w-5" />
                      <span>Submit Ticket</span>
                    </>
                  )}
                </button>
              </form>
            </div>
          )}

          {/* VIEW: TICKET DETAILS VIEW */}
          {activeView === 'ticket-detail' && selectedTicket && (
            <div className="space-y-8">
              
              {/* Back to list and action bar */}
              <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
                <button
                  onClick={() => { setActiveView('tickets'); loadTickets(0); }}
                  className="inline-flex items-center space-x-2 text-slate-400 hover:text-slate-200 transition-all font-semibold"
                >
                  <ChevronRight className="h-5 w-5 rotate-180" />
                  <span>Back to Tickets</span>
                </button>

                {/* Status-based actions depending on roles */}
                <div className="flex flex-wrap gap-2">
                  
                  {/* ADMIN Assignment Dropdown */}
                  {user.role === 'ADMIN' && (
                    <div className="flex items-center space-x-2">
                      <span className="text-slate-400 text-xs font-bold uppercase tracking-wider">Assign Agent:</span>
                      <select
                        value={selectedTicket.agent?.id || ''}
                        onChange={(e) => handleAgentAssignment(e.target.value)}
                        className="input-field py-1.5 px-3 text-xs w-48 cursor-pointer bg-slate-900"
                      >
                        <option value="">Unassigned</option>
                        {agents.map((a) => (
                          <option key={a.id} value={a.id}>{a.fullName} ({a.email})</option>
                        ))}
                      </select>
                    </div>
                  )}

                  {/* Status update rules button based on workflow */}
                  {selectedTicket.status !== 'CLOSED' && (
                    <>
                      {user.role === 'CUSTOMER' && selectedTicket.status === 'RESOLVED' && (
                        <button
                          onClick={() => handleStatusUpdate('CLOSED')}
                          className="px-4 py-2 text-xs font-bold text-white bg-emerald-600 hover:bg-emerald-700 rounded-lg transition-all"
                        >
                          Confirm & Close Ticket
                        </button>
                      )}

                      {user.role === 'AGENT' && selectedTicket.status === 'OPEN' && (
                        <button
                          onClick={() => handleStatusUpdate('IN_PROGRESS')}
                          className="px-4 py-2 text-xs font-bold text-white bg-indigo-600 hover:bg-indigo-700 rounded-lg transition-all"
                        >
                          Start Working (In Progress)
                        </button>
                      )}

                      {user.role === 'AGENT' && selectedTicket.status === 'IN_PROGRESS' && (
                        <button
                          onClick={() => handleStatusUpdate('RESOLVED')}
                          className="px-4 py-2 text-xs font-bold text-white bg-emerald-600 hover:bg-emerald-700 rounded-lg transition-all"
                        >
                          Mark as Resolved
                        </button>
                      )}

                      {user.role === 'ADMIN' && (
                        <div className="flex space-x-1">
                          {selectedTicket.status !== 'IN_PROGRESS' && (
                            <button
                              onClick={() => handleStatusUpdate('IN_PROGRESS')}
                              className="px-3 py-1.5 text-xs font-bold bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg transition-all"
                            >
                              Work
                            </button>
                          )}
                          {selectedTicket.status !== 'RESOLVED' && (
                            <button
                              onClick={() => handleStatusUpdate('RESOLVED')}
                              className="px-3 py-1.5 text-xs font-bold bg-purple-600 hover:bg-purple-700 text-white rounded-lg transition-all"
                            >
                              Resolve
                            </button>
                          )}
                          <button
                            onClick={() => handleStatusUpdate('CLOSED')}
                            className="px-3 py-1.5 text-xs font-bold bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-lg transition-all"
                          >
                            Close
                          </button>
                        </div>
                      )}
                    </>
                  )}

                  {user.role === 'ADMIN' && selectedTicket.status === 'CLOSED' && (
                    <button
                      onClick={() => handleStatusUpdate('OPEN')}
                      className="px-4 py-2 text-xs font-bold text-white bg-amber-600 hover:bg-amber-700 rounded-lg transition-all"
                    >
                      Reopen Ticket
                    </button>
                  )}
                </div>
              </div>

              {/* TICKET DETAILS CANVAS */}
              <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                
                {/* Main details body */}
                <div className="lg:col-span-2 space-y-8">
                  <div className="glass-panel p-8 space-y-6">
                    <div className="flex items-center justify-between">
                      <span className="font-mono text-sm text-indigo-400 font-bold">Ticket #00{selectedTicket.id}</span>
                      <span className={`px-2.5 py-1 rounded-full text-xs font-bold ${
                        selectedTicket.status === 'RESOLVED' ? 'bg-purple-500/20 text-purple-400 border border-purple-500/30' :
                        selectedTicket.status === 'IN_PROGRESS' ? 'bg-sky-500/20 text-sky-400 border border-sky-500/30' :
                        selectedTicket.status === 'CLOSED' ? 'bg-slate-500/20 text-slate-400 border border-slate-500/30' :
                        'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                      }`}>
                        {selectedTicket.status}
                      </span>
                    </div>

                    <div>
                      <h3 className="text-2xl font-extrabold text-white">{selectedTicket.title}</h3>
                      <p className="text-slate-300 text-sm whitespace-pre-wrap mt-4 bg-slate-900/40 p-4 rounded-xl border border-slate-900/60 leading-relaxed">
                        {selectedTicket.description}
                      </p>
                    </div>

                    {/* Agent note updates */}
                    {selectedTicket.agentDescription && !isEditingAgentDesc && (
                      <div className="bg-amber-500/5 border border-amber-500/20 rounded-xl p-4 space-y-2">
                        <p className="text-xs text-amber-400 font-bold uppercase tracking-wider">Agent Internal Note</p>
                        <p className="text-slate-300 text-sm italic">{selectedTicket.agentDescription}</p>
                        {user.role === 'AGENT' && (
                          <button 
                            onClick={() => setIsEditingAgentDesc(true)}
                            className="text-xs font-semibold text-amber-400 hover:text-amber-300 transition-all flex items-center space-x-1"
                          >
                            <Edit className="h-3 w-3" />
                            <span>Edit Note</span>
                          </button>
                        )}
                      </div>
                    )}

                    {user.role === 'AGENT' && (!selectedTicket.agentDescription || isEditingAgentDesc) && (
                      <div className="space-y-3">
                        <label className="block text-xs font-bold text-slate-400 uppercase tracking-wider">Agent Internal Note</label>
                        <textarea
                          rows={3}
                          value={newAgentDescription}
                          onChange={(e) => setNewAgentDescription(e.target.value)}
                          className="input-field"
                          placeholder="Add diagnostic details, resolution instructions, or internal updates..."
                        />
                        <div className="flex space-x-2">
                          <button
                            onClick={handleAgentDescriptionUpdate}
                            className="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-xs font-bold transition-all"
                          >
                            Save Note
                          </button>
                          {isEditingAgentDesc && (
                            <button
                              onClick={() => setIsEditingAgentDesc(false)}
                              className="px-3 py-1.5 bg-slate-900 hover:bg-slate-800 text-slate-400 rounded-lg text-xs font-bold transition-all"
                            >
                              Cancel
                            </button>
                          )}
                        </div>
                      </div>
                    )}
                  </div>

                  {/* COMMENTS COMPONENT */}
                  <div className="glass-panel p-8 space-y-6">
                    <h4 className="font-extrabold text-white text-lg flex items-center space-x-2">
                      <Send className="h-5 w-5 text-indigo-400" />
                      <span>Comments & Activity Log</span>
                    </h4>

                    {/* Comments List */}
                    <div className="space-y-4 max-h-96 overflow-y-auto pr-2">
                      {comments.length === 0 ? (
                        <p className="text-slate-500 text-sm italic">No comments posted yet.</p>
                      ) : (
                        comments.map((c) => (
                          <div key={c.id} className="bg-slate-900/40 p-4 rounded-xl border border-slate-900 space-y-2">
                            <div className="flex justify-between items-center text-xs">
                              <span className="font-bold text-slate-200">{c.commentedBy?.fullName || 'User'} ({c.commentedBy?.role})</span>
                              <span className="text-slate-500">{new Date(c.createdAt).toLocaleString()}</span>
                            </div>
                            <p className="text-slate-300 text-sm leading-relaxed">{c.commentText}</p>
                          </div>
                        ))
                      )}
                    </div>

                    {/* New Comment input form */}
                    {selectedTicket.status !== 'CLOSED' && (
                      <form onSubmit={handleAddComment} className="flex space-x-2">
                        <input
                          type="text"
                          value={commentText}
                          onChange={(e) => setCommentText(e.target.value)}
                          placeholder="Type your comment message..."
                          className="input-field"
                        />
                        <button
                          type="submit"
                          className="px-4 py-3 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl font-bold flex items-center justify-center transition-all shadow-lg shadow-indigo-600/20"
                        >
                          <Send className="h-4 w-4" />
                        </button>
                      </form>
                    )}
                  </div>
                </div>

                {/* Sidebar details panel */}
                <div className="space-y-8">
                  <div className="glass-panel p-6 space-y-6">
                    <h4 className="font-extrabold text-white text-md">Properties Info</h4>
                    
                    <div className="space-y-4 text-sm">
                      <div className="flex justify-between py-2 border-b border-slate-900">
                        <span className="text-slate-400">Created By:</span>
                        <span className="text-white font-semibold">{selectedTicket.customer?.fullName}</span>
                      </div>

                      <div className="flex justify-between py-2 border-b border-slate-900">
                        <span className="text-slate-400">Assigned To:</span>
                        <span className="text-indigo-400 font-semibold">{selectedTicket.agent?.fullName || 'Unassigned'}</span>
                      </div>

                      {/* Dynamic Priority selection */}
                      <div className="flex justify-between py-2 border-b border-slate-900 items-center">
                        <span className="text-slate-400">Priority:</span>
                        {user.role === 'ADMIN' ? (
                          <select
                            value={selectedTicket.priority?.id}
                            onChange={(e) => handlePriorityUpdate(e.target.value)}
                            className="bg-slate-900 text-slate-200 border border-slate-800 rounded px-2 py-0.5 text-xs outline-none cursor-pointer"
                          >
                            {priorities.map((p) => (
                              <option key={p.id} value={p.id}>{p.name}</option>
                            ))}
                          </select>
                        ) : (
                          <span className="text-white font-semibold">{selectedTicket.priority?.name}</span>
                        )}
                      </div>

                      {/* Dynamic Category selection */}
                      <div className="flex justify-between py-2 border-b border-slate-900 items-center">
                        <span className="text-slate-400">Category:</span>
                        {user.role === 'ADMIN' ? (
                          <select
                            value={selectedTicket.category?.id}
                            onChange={(e) => handleCategoryUpdate(e.target.value)}
                            className="bg-slate-900 text-slate-200 border border-slate-800 rounded px-2 py-0.5 text-xs outline-none cursor-pointer"
                          >
                            {categories.map((c) => (
                              <option key={c.id} value={c.id}>{c.name}</option>
                            ))}
                          </select>
                        ) : (
                          <span className="text-white font-semibold">{selectedTicket.category?.name}</span>
                        )}
                      </div>

                      <div className="flex justify-between py-2">
                        <span className="text-slate-400">Last Modified:</span>
                        <span className="text-white font-semibold">{new Date(selectedTicket.updatedAt).toLocaleDateString()}</span>
                      </div>
                    </div>
                  </div>

                  {/* ATTACHMENTS COMPONENT */}
                  <div className="glass-panel p-6 space-y-4">
                    <h4 className="font-extrabold text-white text-md flex items-center space-x-2">
                      <Paperclip className="h-4 w-4 text-indigo-400" />
                      <span>Attachments</span>
                    </h4>

                    {/* Attachments List */}
                    <div className="space-y-2">
                      {attachments.length === 0 ? (
                        <p className="text-slate-500 text-xs italic">No attached files.</p>
                      ) : (
                        attachments.map((att) => (
                          <div key={att.id} className="flex justify-between items-center bg-slate-900/60 p-2.5 rounded-lg border border-slate-900 text-xs">
                            <a
                              href={att.fileUrl}
                              target="_blank"
                              rel="noreferrer"
                              className="text-indigo-400 hover:text-indigo-300 font-semibold truncate max-w-[150px]"
                            >
                              {att.fileName}
                            </a>
                            <div className="flex items-center space-x-1">
                              <a
                                href={att.fileUrl}
                                download
                                className="p-1 hover:bg-slate-800 rounded text-slate-400 hover:text-slate-200"
                              >
                                <Download className="h-3.5 w-3.5" />
                              </a>
                              {(user.role === 'ADMIN' || user.id === att.uploadedBy?.id) && (
                                <button
                                  onClick={() => handleDeleteAttachment(att.id)}
                                  className="p-1 hover:bg-slate-800 rounded text-red-400 hover:text-red-300"
                                >
                                  <Trash2 className="h-3.5 w-3.5" />
                                </button>
                              )}
                            </div>
                          </div>
                        ))
                      )}
                    </div>

                    {/* Upload button form */}
                    {selectedTicket.status !== 'CLOSED' && (
                      <div className="pt-2">
                        <label className="w-full flex items-center justify-center space-x-2 py-2 px-3 border border-dashed border-slate-800 hover:border-slate-700 bg-slate-900/20 hover:bg-slate-900/40 text-slate-400 hover:text-slate-200 rounded-lg text-xs font-semibold cursor-pointer transition-all">
                          <Paperclip className="h-3.5 w-3.5" />
                          <span>Attach New File</span>
                          <input
                            type="file"
                            className="hidden"
                            onChange={handleAttachmentUpload}
                          />
                        </label>
                      </div>
                    )}
                  </div>

                  {/* CUSTOMER RATING COMPONENT */}
                  {selectedTicket.status === 'CLOSED' && (
                    <div className="glass-panel p-6 space-y-4">
                      <h4 className="font-extrabold text-white text-md flex items-center space-x-2">
                        <Star className="h-4 w-4 text-amber-400" />
                        <span>Ticket Rating</span>
                      </h4>

                      {ratingDetail ? (
                        <div className="space-y-2">
                          <div className="flex space-x-1 text-amber-400">
                            {Array.from({ length: ratingDetail.rating }).map((_, idx) => (
                              <Star key={idx} className="h-4 w-4 fill-amber-400" />
                            ))}
                          </div>
                          {ratingDetail.comment && (
                            <p className="text-xs text-slate-300 italic">"{ratingDetail.comment}"</p>
                          )}
                        </div>
                      ) : user.role === 'CUSTOMER' && !isRatingSubmitted ? (
                        <form onSubmit={handleSubmitRating} className="space-y-4">
                          <div>
                            <label className="block text-xs font-bold text-slate-400 mb-1">Stars (1-5)</label>
                            <input
                              type="number"
                              min="1"
                              max="5"
                              value={ratingValue}
                              onChange={(e) => setRatingValue(parseInt(e.target.value))}
                              className="input-field py-1 px-2 text-xs w-20"
                            />
                          </div>
                          <div>
                            <label className="block text-xs font-bold text-slate-400 mb-1">Review Comment</label>
                            <input
                              type="text"
                              value={ratingComment}
                              onChange={(e) => setRatingComment(e.target.value)}
                              className="input-field py-1.5 text-xs"
                              placeholder="Share your experience..."
                            />
                          </div>
                          <button
                            type="submit"
                            className="w-full py-1.5 text-xs font-bold text-slate-950 bg-amber-400 hover:bg-amber-300 rounded-lg transition-all"
                          >
                            Submit Review
                          </button>
                        </form>
                      ) : (
                        <p className="text-slate-500 text-xs italic">No feedback submitted.</p>
                      )}
                    </div>
                  )}

                </div>
              </div>

            </div>
          )}

          {/* VIEW: ADMIN USER MANAGEMENT */}
          {activeView === 'users' && user.role === 'ADMIN' && (
            <div className="space-y-8">
              <div>
                <h2 className="text-3xl font-extrabold text-white tracking-tight">System User Directory</h2>
                <p className="text-slate-400 text-sm mt-1">Add, configure, and update user credentials and security roles.</p>
              </div>

              {/* User management Grid */}
              <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                
                {/* User creator form */}
                <div className="glass-panel p-6 space-y-6">
                  <h4 className="font-extrabold text-white text-lg">Create System Account</h4>
                  
                  {/* Account Type Tabs */}
                  <div className="grid grid-cols-2 gap-1 p-1 bg-slate-900 rounded-lg">
                    <button
                      onClick={() => setCreateUserTab('agent')}
                      className={`py-1 text-xs font-bold rounded-md transition-all ${
                        createUserTab === 'agent'
                          ? 'bg-indigo-600 text-white'
                          : 'text-slate-400'
                      }`}
                    >
                      Support Agent
                    </button>
                    <button
                      onClick={() => setCreateUserTab('customer')}
                      className={`py-1 text-xs font-bold rounded-md transition-all ${
                        createUserTab === 'customer'
                          ? 'bg-indigo-600 text-white'
                          : 'text-slate-400'
                      }`}
                    >
                      Customer
                    </button>
                  </div>

                  {adminUserError && (
                    <div className="text-xs text-red-400 bg-red-500/10 border border-red-500/20 p-2.5 rounded-lg">
                      {adminUserError}
                    </div>
                  )}

                  {adminUserSuccess && (
                    <div className="text-xs text-emerald-400 bg-emerald-500/10 border border-emerald-500/20 p-2.5 rounded-lg">
                      {adminUserSuccess}
                    </div>
                  )}

                  <form onSubmit={handleAdminCreateUser} className="space-y-4">
                    <div>
                      <label className="block text-xs font-bold text-slate-400 mb-1">Full Name</label>
                      <input
                        type="text"
                        required
                        value={adminUserFullName}
                        onChange={(e) => setAdminUserFullName(e.target.value)}
                        className="input-field py-2 text-sm"
                        placeholder="John Doe"
                      />
                    </div>

                    <div>
                      <label className="block text-xs font-bold text-slate-400 mb-1">Email Address</label>
                      <input
                        type="email"
                        required
                        value={adminUserEmail}
                        onChange={(e) => setAdminUserEmail(e.target.value)}
                        className="input-field py-2 text-sm"
                        placeholder="email@example.com"
                      />
                    </div>

                    <div>
                      <label className="block text-xs font-bold text-slate-400 mb-1">Password</label>
                      <input
                        type="password"
                        required
                        value={adminUserPassword}
                        onChange={(e) => setAdminUserPassword(e.target.value)}
                        className="input-field py-2 text-sm"
                        placeholder="••••••••"
                      />
                    </div>

                    <button type="submit" className="w-full btn-primary py-2.5 text-sm">
                      Create Account
                    </button>
                  </form>
                </div>

                {/* Users Directory Table */}
                <div className="lg:col-span-2 glass-panel p-6 space-y-4">
                  <h4 className="font-extrabold text-white text-lg">Active Accounts</h4>
                  
                  <div className="overflow-x-auto">
                    <table className="w-full text-left text-sm">
                      <thead>
                        <tr className="text-slate-400 text-xs font-bold uppercase tracking-wider border-b border-slate-900 pb-2">
                          <th className="py-2">User info</th>
                          <th className="py-2">Security Role</th>
                          <th className="py-2">Status</th>
                          <th className="py-2 text-right">Actions</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-900/60">
                        {usersList.map((u) => (
                          <tr key={u.id} className="text-slate-300">
                            <td className="py-3">
                              <p className="font-semibold text-white">{u.fullName}</p>
                              <p className="text-xs text-slate-400">{u.email}</p>
                            </td>
                            <td className="py-3">
                              <span className="text-xs font-bold px-2 py-0.5 rounded bg-slate-900 border border-slate-800">
                                {u.role}
                              </span>
                            </td>
                            <td className="py-3">
                              <span className={`inline-flex h-2 w-2 rounded-full mr-2 ${
                                u.status === 'ACTIVE' ? 'bg-emerald-500' : 'bg-red-500'
                              }`} />
                              <span className="text-xs font-semibold">{u.status}</span>
                            </td>
                            <td className="py-3 text-right">
                              <button
                                onClick={() => handleToggleUserActive(u)}
                                className={`px-2 py-1 text-xs font-bold rounded-lg border transition-all ${
                                  u.status === 'ACTIVE' 
                                    ? 'bg-red-500/10 border-red-500/20 text-red-400 hover:bg-red-500/20' 
                                    : 'bg-emerald-500/10 border-emerald-500/20 text-emerald-400 hover:bg-emerald-500/20'
                                }`}
                              >
                                {u.status === 'ACTIVE' ? 'Deactivate' : 'Activate'}
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>

              </div>
            </div>
          )}

          {/* VIEW: ADMIN CATEGORIES */}
          {activeView === 'categories' && user.role === 'ADMIN' && (
            <div className="max-w-3xl mx-auto space-y-8">
              <div>
                <h2 className="text-3xl font-extrabold text-white tracking-tight">Ticket Categories</h2>
                <p className="text-slate-400 text-sm mt-1">Configure structural divisions for sorting incoming help queries.</p>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
                {/* Category Creator Form */}
                <form onSubmit={handleCreateCategory} className="glass-panel p-6 space-y-4">
                  <h4 className="font-extrabold text-white text-md">Add New Category</h4>
                  
                  <div>
                    <label className="block text-xs font-bold text-slate-400 mb-1">Category Name</label>
                    <input
                      type="text"
                      required
                      value={adminCatName}
                      onChange={(e) => setAdminCatName(e.target.value)}
                      className="input-field text-sm"
                      placeholder="Billing, Networking, Hardware..."
                    />
                  </div>

                  <div>
                    <label className="block text-xs font-bold text-slate-400 mb-1">Description (Optional)</label>
                    <input
                      type="text"
                      value={adminCatDesc}
                      onChange={(e) => setAdminCatDesc(e.target.value)}
                      className="input-field text-sm"
                      placeholder="Brief details about category range..."
                    />
                  </div>

                  <button type="submit" className="w-full btn-primary py-2 text-sm">
                    Add Category
                  </button>
                </form>

                {/* Categories List */}
                <div className="glass-panel p-6 space-y-4">
                  <h4 className="font-extrabold text-white text-md">Registered Categories</h4>
                  <div className="space-y-3">
                    {categories.map((c) => (
                      <div key={c.id} className="bg-slate-900/60 p-3 rounded-lg border border-slate-900 text-sm">
                        <p className="font-bold text-white">{c.name}</p>
                        {c.description && <p className="text-xs text-slate-400 mt-1">{c.description}</p>}
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* VIEW: ADMIN PRIORITIES */}
          {activeView === 'priorities' && user.role === 'ADMIN' && (
            <div className="max-w-3xl mx-auto space-y-8">
              <div>
                <h2 className="text-3xl font-extrabold text-white tracking-tight">Issue Priorities</h2>
                <p className="text-slate-400 text-sm mt-1">Configure urgency hierarchy tags for handling support requests.</p>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
                {/* Priority Creator Form */}
                <form onSubmit={handleCreatePriority} className="glass-panel p-6 space-y-4">
                  <h4 className="font-extrabold text-white text-md">Add New Priority Level</h4>
                  
                  <div>
                    <label className="block text-xs font-bold text-slate-400 mb-1">Priority Name</label>
                    <input
                      type="text"
                      required
                      value={adminPriorityName}
                      onChange={(e) => setAdminPriorityName(e.target.value)}
                      className="input-field text-sm"
                      placeholder="URGENT, CRITICAL, SLOW..."
                    />
                  </div>

                  <div>
                    <label className="block text-xs font-bold text-slate-400 mb-1">SLA Resolution Time (Hours)</label>
                    <input
                      type="number"
                      required
                      min="1"
                      value={adminPriorityWeight}
                      onChange={(e) => setAdminPriorityWeight(parseInt(e.target.value))}
                      className="input-field text-sm"
                    />
                  </div>

                  <button type="submit" className="w-full btn-primary py-2 text-sm">
                    Add Priority
                  </button>
                </form>

                {/* Priorities List */}
                <div className="glass-panel p-6 space-y-4">
                  <h4 className="font-extrabold text-white text-md">Configured Urgencies</h4>
                  <div className="space-y-3">
                    {priorities.map((p) => (
                      <div key={p.id} className="flex justify-between items-center bg-slate-900/60 p-3 rounded-lg border border-slate-900 text-sm">
                        <span className="font-bold text-white">{p.name}</span>
                        <span className="text-xs bg-indigo-500/10 text-indigo-400 font-semibold px-2 py-0.5 rounded border border-indigo-500/20">
                          SLA: {p.slaHours} hours
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* VIEW: ADMIN REPORTS */}
          {activeView === 'reports' && user.role === 'ADMIN' && (
            <div className="max-w-2xl mx-auto space-y-8">
              <div>
                <h2 className="text-3xl font-extrabold text-white tracking-tight">Data Analytics Reports</h2>
                <p className="text-slate-400 text-sm mt-1">Export fully structured ticketing logs for offline storage and review.</p>
              </div>

              <div className="glass-panel p-8 space-y-6 text-center">
                <div className="inline-flex h-16 w-16 items-center justify-center rounded-2xl bg-indigo-500/10 text-indigo-400 mb-2">
                  <FileSpreadsheet className="h-8 w-8 text-indigo-400" />
                </div>
                <div>
                  <h3 className="text-xl font-bold text-white">Spreadsheet Ticketing Report</h3>
                  <p className="text-slate-400 text-sm mt-1 max-w-sm mx-auto">
                    Export all ticket details, description logs, timeline history, and resolution metrics into a structured spreadsheet.
                  </p>
                </div>

                <button 
                  onClick={handleExportReport}
                  className="btn-primary py-3 px-8 flex items-center justify-center space-x-2 mx-auto"
                >
                  <Download className="h-5 w-5" />
                  <span>Generate & Download CSV Report</span>
                </button>
              </div>
            </div>
          )}

        </div>
      </main>
    </div>
  );
}
