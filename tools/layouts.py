"""Translate the local CEM reference pack into neutral pivots and box UVs for the legacy renderer."""
import json
from pathlib import Path
import sys

source = Path(sys.argv[1]) if len(sys.argv)>1 else Path('../References/cemTemplateModels/assets/minecraft/optifine/cem')
target = Path('src/main/resources/assets/mobrewindvanilla/layouts')
target.mkdir(exist_ok=True)
names = ('frog tadpole goat axolotl llama llama_decor parrot allay vex copper_golem drowned drowned_outer parched').split()
for name in names:
    model = json.loads((source/(name+'.jem')).read_text())
    parts = {}
    for node in model['models']:
        assert node['invertAxis'] == 'xy'
        x,y,z = node['translate']
        pivot = [x,y,-z]
        boxes = []
        for b in node.get('boxes',[]):
            u,v=b['textureOffset']
            a,h,c,w,d,l=b['coordinates']
            boxes.append([u,v,round(-a-w-x,4),round(-h-d-y,4),round(c+z,4),w,d,l,b.get('sizeAdd',0)])
        for child in node.get('submodels',[]):
            if child['id']=='mirror':
                for b in child['boxes']:
                    a,h,c,w,d,l=b['coordinates']
                    boxes.append([*b['textureOffset'],-a-w-x,-h-d-y,c+z,w,d,l,0,1])
            elif child['id']=='feather':
                boxes.append([2,18,0,-6.5,-2,0,5,4,0])
            elif child['id'].endswith('wing_rotation'):
                boxes.append([19,8,-.5,0,-1.5,1,5,3,0])
            else: raise ValueError(child['id'])
        if boxes: parts[node['part']]={'pivot':pivot,'boxes':boxes}
    output={'size':model['textureSize'],'parts':parts}
    (target/(name+'.json')).write_text(json.dumps(output,separators=(',',':'))+'\n')
