import { useState } from 'react';
import { NODE_CATEGORIES } from '../../utils/constants';
import type { NodeTemplate } from '../../types';
import './NodePanel.css';

const categoryIcons: Record<string, string> = {
  llm: '\u{1F916}',
  tools: '\u{1F527}',
};

export function NodePanel() {
  const [expandedCategories, setExpandedCategories] = useState<Record<string, boolean>>({
    llm: true,
    tools: true,
  });

  const toggleCategory = (id: string) => {
    setExpandedCategories((prev) => ({ ...prev, [id]: !prev[id] }));
  };

  const onDragStart = (event: React.DragEvent, template: NodeTemplate) => {
    event.dataTransfer.setData('application/knowagent-node', JSON.stringify(template));
    event.dataTransfer.effectAllowed = 'move';
  };

  return (
    <div className="node-panel">
      <div className="node-panel-header">
        <h3>节点库</h3>
      </div>
      <div className="node-panel-body">
        {NODE_CATEGORIES.map((category) => (
          <div key={category.id} className="node-category">
            <div
              className="category-header"
              onClick={() => toggleCategory(category.id)}
            >
              <span className="category-arrow">
                {expandedCategories[category.id] ? '\u25BC' : '\u25B6'}
              </span>
              <span className="category-icon">{categoryIcons[category.id]}</span>
              <span className="category-name">{category.name}</span>
            </div>
            {expandedCategories[category.id] && (
              <div className="category-nodes">
                {category.templates.map((template, idx) => (
                  <div
                    key={`${template.type}-${template.providerType || idx}`}
                    className="node-template-item"
                    draggable
                    onDragStart={(e) => onDragStart(e, template)}
                  >
                    <span className="template-dot" />
                    <span className="template-label">{template.label}</span>
                  </div>
                ))}
              </div>
            )}
          </div>
        ))}
      </div>
      <div className="node-panel-footer">
        <p className="drag-hint">拖拽节点到画布中使用</p>
      </div>
    </div>
  );
}
