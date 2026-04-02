import { Toolbar } from './components/common/Toolbar';
import { NodePanel } from './components/panels/NodePanel';
import { WorkflowCanvas } from './components/canvas/WorkflowCanvas';
import { ConfigPanel } from './components/panels/ConfigPanel';
import { DebugDrawer } from './components/panels/DebugDrawer';
import './App.css';

function App() {
  return (
    <div className="app">
      <Toolbar />
      <div className="app-body">
        <NodePanel />
        <WorkflowCanvas />
        <ConfigPanel />
      </div>
      <DebugDrawer />
    </div>
  );
}

export default App;
