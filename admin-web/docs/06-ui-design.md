# 06 – UI Design

## Layout Structure
```
┌──────────────────────────────────────────────┐
│  ┌────────┐  Header (Admin name, Logout)     │
│  │        ├──────────────────────────────────┤
│  │Sidebar │                                  │
│  │        │        Main Content              │
│  │ Dash   │                                  │
│  │ Compl. │                                  │
│  │ Reports│                                  │
│  │ Profile│                                  │
│  └────────┴──────────────────────────────────┘
```

## Color Palette
| Element | Color |
|---------|-------|
| Primary | `#1E88E5` |
| Secondary | `#43A047` |
| Pending | `#FB8C00` |
| In Progress | `#1E88E5` |
| Resolved | `#43A047` |
| Background | `#F5F7FA` |
| Surface | `#FFFFFF` |
| Text | `#212121` |

## Status Badge
```tsx
const statusColor = {
  PENDING: 'bg-orange-100 text-orange-800',
  IN_PROGRESS: 'bg-blue-100 text-blue-800',
  RESOLVED: 'bg-green-100 text-green-800',
};
```

## Key Components

### StatCard
```
┌──────────────────┐
│  [Icon]  Total   │
│          25      │
└──────────────────┘
```

### Complaint Table
| ID | Student | Category | Room | Title | Status | Date | Action |
|----|---------|----------|------|-------|--------|------|--------|
| C1023 | Rahim | Electrical | 301 | Fan | 🟠 Pending | 12 Dec | View |

### Status Dropdown
```
[Pending ▼]
  • Pending
  • In Progress
  • Resolved
```

### Complaint Detail Layout
```
┌────────────────────┬─────────────────────┐
│  Image Preview     │  Manage Panel       │
│  ┌──────────────┐  │  Status [▼]         │
│  │              │  │  Assign Staff [▼]   │
│  └──────────────┘  │  Remarks [______]   │
│  Category: ...     │  [ Update ]         │
│  Room: 301         │                     │
│  Description: ...  │  Timeline           │
│                    │  ● Submitted        │
│                    │  ● In Progress      │
└────────────────────┴─────────────────────┘
```

## Responsive Breakpoints
| Breakpoint | Layout |
|-----------|--------|
| ≥ 1024px | Sidebar fixed + content |
| 768–1023px | Sidebar collapsible |
| < 768px | Drawer sidebar, table → cards |

## Accessibility
- সব button-এ `aria-label`
- Keyboard navigation
- Contrast ratio ≥ 4.5:1
- Focus ring দৃশ্যমান