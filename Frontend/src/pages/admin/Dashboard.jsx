import { TrendingUp, TrendingDown, Package, ShoppingCart, DollarSign, Users, AlertCircle, CheckCircle, ArrowRight, } from 'lucide-react';
import { LineChart, Line, BarChart, Bar, PieChart, Pie, Cell, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { Link } from 'react-router';
export function Dashboard() {
    const kpis = [];
    const revenueData = [];
    const inventoryDistribution = [];
    const franchisePerformance = [];
    const alerts = [];
    const recentOrders = [];
    return (<div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Franchise Management Hub</h1>
        <p className="text-gray-600 mt-1">Real-time insights and system overview</p>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {kpis.map((kpi) => {
            const Icon = kpi.icon;
            const TrendIcon = kpi.trend === 'up' ? TrendingUp : TrendingDown;
            return (<div key={kpi.title} className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
              <div className="flex items-center justify-between mb-4">
                <div className={`${kpi.color} p-3 rounded-lg`}>
                  <Icon className="w-6 h-6 text-white"/>
                </div>
                <div className={`flex items-center gap-1 text-sm font-medium ${kpi.trend === 'up' ? 'text-green-600' : 'text-red-600'}`}>
                  <TrendIcon className="w-4 h-4"/>
                  {kpi.change}
                </div>
              </div>
              <h3 className="text-gray-600 text-sm mb-1">{kpi.title}</h3>
              <p className="text-3xl font-bold text-gray-900">{kpi.value}</p>
            </div>);
        })}
      </div>

      {/* Charts Row */}
      <div className="grid lg:grid-cols-2 gap-6">
        {/* Revenue Trend */}
        <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">Revenue Trend</h3>
          <ResponsiveContainer width="100%" height={300}>
            <LineChart data={revenueData}>
              <CartesianGrid strokeDasharray="3 3"/>
              <XAxis dataKey="month"/>
              <YAxis />
              <Tooltip />
              <Legend />
              <Line type="monotone" dataKey="revenue" stroke="#d97706" strokeWidth={2} name="Revenue ($)"/>
            </LineChart>
          </ResponsiveContainer>
        </div>

        {/* Inventory Distribution */}
        <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">Inventory Distribution</h3>
          <ResponsiveContainer width="100%" height={300}>
            <PieChart>
              <Pie data={inventoryDistribution} cx="50%" cy="50%" labelLine={false} label={({ name, percent }) => `${name}: ${(percent * 100).toFixed(0)}%`} outerRadius={100} fill="#8884d8" dataKey="value">
                {inventoryDistribution.map((entry, index) => (<Cell key={`cell-${index}`} fill={entry.color}/>))}
              </Pie>
              <Tooltip />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Franchise Performance */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <h3 className="text-lg font-semibold text-gray-900 mb-4">Regional Performance</h3>
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={franchisePerformance}>
            <CartesianGrid strokeDasharray="3 3"/>
            <XAxis dataKey="name"/>
            <YAxis yAxisId="left" orientation="left" stroke="#d97706"/>
            <YAxis yAxisId="right" orientation="right" stroke="#10b981"/>
            <Tooltip />
            <Legend />
            <Bar yAxisId="left" dataKey="sales" fill="#d97706" name="Sales ($)"/>
            <Bar yAxisId="right" dataKey="compliance" fill="#10b981" name="Compliance (%)"/>
          </BarChart>
        </ResponsiveContainer>
      </div>

      {/* Alerts and Recent Activity */}
      <div className="grid lg:grid-cols-2 gap-6">
        {/* System Alerts */}
        <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-lg font-semibold text-gray-900">System Alerts</h3>
            <Link to="/admin/settings" className="text-sm text-amber-600 hover:text-amber-700 font-medium">
              View All
            </Link>
          </div>
          <div className="space-y-3">
            {alerts.map((alert, index) => (<div key={index} className={`p-4 rounded-lg border-l-4 ${alert.type === 'critical'
                ? 'bg-red-50 border-red-500'
                : alert.type === 'warning'
                    ? 'bg-yellow-50 border-yellow-500'
                    : 'bg-blue-50 border-blue-500'}`}>
                <div className="flex items-start gap-3">
                  <AlertCircle className={`w-5 h-5 flex-shrink-0 ${alert.type === 'critical'
                ? 'text-red-600'
                : alert.type === 'warning'
                    ? 'text-yellow-600'
                    : 'text-blue-600'}`}/>
                  <div className="flex-1">
                    <p className="font-medium text-gray-900 text-sm">{alert.title}</p>
                    <p className="text-sm text-gray-600 mt-1">{alert.message}</p>
                    <p className="text-xs text-gray-500 mt-2">{alert.time}</p>
                  </div>
                </div>
              </div>))}
          </div>
        </div>

        {/* Recent Orders */}
        <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-lg font-semibold text-gray-900">Recent Orders</h3>
            <Link to="/admin/suppliers" className="text-sm text-amber-600 hover:text-amber-700 font-medium">
              View All
            </Link>
          </div>
          <div className="space-y-3">
            {recentOrders.map((order) => (<div key={order.id} className="flex items-center justify-between p-4 bg-gray-50 rounded-lg">
                <div>
                  <p className="font-medium text-gray-900">{order.id}</p>
                  <p className="text-sm text-gray-600">{order.franchise}</p>
                  <p className="text-xs text-gray-500 mt-1">{order.date}</p>
                </div>
                <div className="text-right">
                  <p className="font-semibold text-gray-900">{order.amount}</p>
                  <span className={`inline-block px-2 py-1 rounded-full text-xs font-medium mt-1 ${order.status === 'Delivered'
                ? 'bg-green-100 text-green-700'
                : order.status === 'Shipped'
                    ? 'bg-blue-100 text-blue-700'
                    : 'bg-yellow-100 text-yellow-700'}`}>
                    {order.status}
                  </span>
                </div>
              </div>))}
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Link to="/admin/suppliers/create" className="bg-amber-600 hover:bg-amber-700 text-white rounded-xl p-6 transition-colors group">
          <ShoppingCart className="w-8 h-8 mb-3"/>
          <h4 className="font-semibold mb-1">Create Supplier</h4>
          <p className="text-sm text-amber-100">Register new supplier profile</p>
          <ArrowRight className="w-5 h-5 mt-3 group-hover:translate-x-1 transition-transform"/>
        </Link>

        <Link to="/admin/products" className="bg-white border-2 border-gray-200 hover:border-amber-600 rounded-xl p-6 transition-colors group">
          <Package className="w-8 h-8 mb-3 text-amber-600"/>
          <h4 className="font-semibold mb-1 text-gray-900">Product Management</h4>
          <p className="text-sm text-gray-600">View and update products</p>
          <ArrowRight className="w-5 h-5 mt-3 text-amber-600 group-hover:translate-x-1 transition-transform"/>
        </Link>

        <Link to="/admin/suppliers/dashboard" className="bg-white border-2 border-gray-200 hover:border-amber-600 rounded-xl p-6 transition-colors group">
          <CheckCircle className="w-8 h-8 mb-3 text-amber-600"/>
          <h4 className="font-semibold mb-1 text-gray-900">Supplier Dashboard</h4>
          <p className="text-sm text-gray-600">Monitor supplier health</p>
          <ArrowRight className="w-5 h-5 mt-3 text-amber-600 group-hover:translate-x-1 transition-transform"/>
        </Link>

        <Link to="/admin/suppliers" className="bg-white border-2 border-gray-200 hover:border-amber-600 rounded-xl p-6 transition-colors group">
          <Users className="w-8 h-8 mb-3 text-amber-600"/>
          <h4 className="font-semibold mb-1 text-gray-900">Supplier Hub</h4>
          <p className="text-sm text-gray-600">Manage supplier network</p>
          <ArrowRight className="w-5 h-5 mt-3 text-amber-600 group-hover:translate-x-1 transition-transform"/>
        </Link>
      </div>
    </div>);
}
